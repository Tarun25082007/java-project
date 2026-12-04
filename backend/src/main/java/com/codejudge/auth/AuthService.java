package com.codejudge.auth;

import com.codejudge.common.dto.AuthDtos.AuthResponse;
import com.codejudge.common.dto.AuthDtos.LoginRequest;
import com.codejudge.common.dto.AuthDtos.RegisterRequest;
import com.codejudge.common.dto.AuthDtos.UserProfileResponse;
import com.codejudge.data.exception.BadRequestException;
import com.codejudge.data.exception.ResourceNotFoundException;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final Environment environment;

    @Value("${app.auth.instructor-invite-code:}")
    private String instructorInviteCode;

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
        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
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

    private String resolveRegistrationRole(RegisterRequest request) {
        if (!"INSTRUCTOR".equalsIgnoreCase(request.role())) {
            return "STUDENT";
        }
        boolean isProd = environment != null && environment.acceptsProfiles(Profiles.of("prod"));
        boolean hasConfiguredCode = instructorInviteCode != null && !instructorInviteCode.isBlank();
        if (hasConfiguredCode) {
            String provided = request.inviteCode() == null ? "" : request.inviteCode().trim();
            if (!MessageDigest.isEqual(
                    provided.getBytes(StandardCharsets.UTF_8),
                    instructorInviteCode.trim().getBytes(StandardCharsets.UTF_8))) {
                throw new BadRequestException("Invalid or missing instructor invite code");
            }
            return "INSTRUCTOR";
        }
        if (isProd) {
            throw new BadRequestException("Instructor self-registration is disabled without an invite code");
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
}
