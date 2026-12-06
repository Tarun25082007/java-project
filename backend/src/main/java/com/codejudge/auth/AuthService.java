package com.codejudge.auth;

import com.codejudge.common.dto.AuthDtos.AuthResponse;
import com.codejudge.common.dto.AuthDtos.GoogleLoginRequest;
import com.codejudge.common.dto.AuthDtos.LoginRequest;
import com.codejudge.common.dto.AuthDtos.RegisterRequest;
import com.codejudge.common.dto.AuthDtos.UserProfileResponse;
import com.codejudge.data.exception.BadRequestException;
import com.codejudge.data.exception.ResourceNotFoundException;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final Environment environment;

    @Value("${app.auth.instructor-invite-code:}")
    private String instructorInviteCode;

    @Value("${app.auth.google-client-id:}")
    private String googleClientId;

    @Transactional
    public AuthResult register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        String username = request.username().trim();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("An account with this email already exists");
        }
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new BadRequestException("This username is already taken");
        }

        String role = resolveRegistrationRole(request);
        User user = User.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .displayName(request.displayName().trim())
                .role(role)
                .createdAt(LocalDateTime.now())
                .build();

        User saved = userRepository.save(user);
        return issueTokens(saved);
    }

    @Transactional(readOnly = true)
    public AuthResult login(LoginRequest request) {
        String requestedRole = normalizeRole(request.role());
        if ("INSTRUCTOR".equals(requestedRole)) {
            verifyInstructorInviteCode(request.inviteCode());
        }

        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        if ("INSTRUCTOR".equals(requestedRole) && !"INSTRUCTOR".equalsIgnoreCase(user.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This account does not have instructor access");
        }
        return issueTokens(user);
    }

    @Transactional
    public AuthResult googleLogin(GoogleLoginRequest request) {
        String requestedRole = normalizeRole(request.role());
        if ("INSTRUCTOR".equals(requestedRole)) {
            verifyInstructorInviteCode(request.inviteCode());
        }

        GoogleUserInfo googleUser = verifyGoogleIdToken(request.idToken());
        String email = googleUser.email().trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmailIgnoreCase(email).orElse(null);
        if (user == null) {
            String displayName = googleUser.displayName() != null && !googleUser.displayName().isBlank()
                    ? googleUser.displayName().trim()
                    : email.substring(0, email.indexOf('@'));
            if (displayName.length() > 128) {
                displayName = displayName.substring(0, 128);
            }
            user = User.builder()
                    .username(generateUniqueUsername(email))
                    .email(email)
                    .passwordHash(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .displayName(displayName)
                    .role(requestedRole)
                    .createdAt(LocalDateTime.now())
                    .build();
            user = userRepository.save(user);
        } else if ("INSTRUCTOR".equals(requestedRole) && !"INSTRUCTOR".equalsIgnoreCase(user.getRole())) {
            user.setRole("INSTRUCTOR");
            user = userRepository.save(user);
        }

        return issueTokens(user);
    }

    @Transactional(readOnly = true)
    public AuthResult refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BadCredentialsException("Missing refresh token");
        }
        Claims claims;
        try {
            claims = jwtService.parseAndValidate(refreshToken);
        } catch (Exception ex) {
            throw new BadCredentialsException("Invalid or expired refresh token");
        }
        if (!"REFRESH".equals(claims.get("type", String.class))) {
            throw new BadCredentialsException("Invalid token type");
        }
        User user = userRepository.findByEmailIgnoreCase(claims.getSubject())
                .orElseThrow(() -> new BadCredentialsException("User no longer exists"));
        Long tokenVer = claims.get("ver", Long.class);
        if (tokenVer == null || tokenVer != user.getTokenVersion()) {
            throw new BadCredentialsException("Refresh token has been revoked");
        }
        return issueTokens(user);
    }

    @Transactional
    public void revokeTokens(User user) {
        if (user == null || user.getId() == null) {
            return;
        }
        userRepository.findById(user.getId()).ifPresent(persisted -> {
            persisted.setTokenVersion(persisted.getTokenVersion() + 1);
            userRepository.save(persisted);
        });
    }

    @Transactional
    public void revokeTokensByRefreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        try {
            Claims claims = jwtService.parseAndValidate(refreshToken);
            if (!"REFRESH".equals(claims.get("type", String.class))) {
                return;
            }
            String email = claims.getSubject();
            if (email != null && !email.isBlank()) {
                userRepository.findByEmailIgnoreCase(email).ifPresent(this::revokeTokens);
            }
        } catch (Exception ignored) {
            // Ignore invalid or expired refresh tokens during logout
        }
    }

    @Transactional(readOnly = true)
    public UserProfileResponse me(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toProfile(user);
    }

    private String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return "STUDENT";
        }
        String normalized = role.trim().toUpperCase(Locale.ROOT);
        if (!"STUDENT".equals(normalized) && !"INSTRUCTOR".equals(normalized)) {
            throw new BadRequestException("Invalid role");
        }
        return normalized;
    }

    private void verifyInstructorInviteCode(String providedInviteCode) {
        if (instructorInviteCode == null || instructorInviteCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid instructor invite code");
        }
        String provided = providedInviteCode == null ? "" : providedInviteCode.trim();
        if (provided.isEmpty() || !MessageDigest.isEqual(
                provided.getBytes(StandardCharsets.UTF_8),
                instructorInviteCode.trim().getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid instructor invite code");
        }
    }

    protected GoogleUserInfo verifyGoogleIdToken(String idToken) {
        if (googleClientId == null || googleClientId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Google sign-in is not configured on the server");
        }
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(),
                    GsonFactory.getDefaultInstance()
            )
                    .setAudience(Collections.singletonList(googleClientId.trim()))
                    .build();
            GoogleIdToken verified = verifier.verify(idToken);
            if (verified == null) {
                throw new BadCredentialsException("Invalid or expired Google token");
            }
            GoogleIdToken.Payload payload = verified.getPayload();
            if (!Boolean.TRUE.equals(payload.getEmailVerified()) || payload.getEmail() == null || payload.getEmail().isBlank()) {
                throw new BadCredentialsException("Google account email is not verified");
            }
            Object nameClaim = payload.get("name");
            String displayName = nameClaim != null ? String.valueOf(nameClaim) : null;
            return new GoogleUserInfo(payload.getEmail(), displayName);
        } catch (BadCredentialsException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BadCredentialsException("Invalid or expired Google token");
        }
    }

    private String generateUniqueUsername(String email) {
        int atIndex = email.indexOf('@');
        String localPart = atIndex > 0 ? email.substring(0, atIndex) : email;
        String base = localPart.replaceAll("[^a-zA-Z0-9._-]", "_");
        if (base.length() < 3) {
            base = (base + "_user").substring(0, Math.max(3, Math.min(base.length() + 5, 50)));
        }
        if (base.length() > 50) {
            base = base.substring(0, 50);
        }
        String candidate = base;
        int attempt = 0;
        while (userRepository.existsByUsernameIgnoreCase(candidate)) {
            attempt++;
            String suffix = "_" + (attempt < 100 ? attempt : UUID.randomUUID().toString().substring(0, 6));
            candidate = base + suffix;
        }
        return candidate;
    }

    private String resolveRegistrationRole(RegisterRequest request) {
        if (!"INSTRUCTOR".equalsIgnoreCase(request.role())) {
            return "STUDENT";
        }
        boolean hasConfiguredCode = instructorInviteCode != null && !instructorInviteCode.isBlank();
        if (!hasConfiguredCode) {
            throw new BadRequestException("Instructor self-registration is disabled without an invite code");
        }
        String provided = request.inviteCode() == null ? "" : request.inviteCode().trim();
        if (!MessageDigest.isEqual(
                provided.getBytes(StandardCharsets.UTF_8),
                instructorInviteCode.trim().getBytes(StandardCharsets.UTF_8))) {
            throw new BadRequestException("Invalid or missing instructor invite code");
        }
        return "INSTRUCTOR";
    }

    private AuthResult issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        return new AuthResult(new AuthResponse(accessToken, toProfile(user)), refreshToken);
    }

    public static UserProfileResponse toProfile(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName(),
                user.getRole()
        );
    }

    public record AuthResult(AuthResponse response, String refreshToken) {
    }

    public record GoogleUserInfo(String email, String displayName) {
    }
}
