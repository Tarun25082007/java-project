package com.codejudge.auth;

import com.codejudge.common.dto.AuthDtos.AuthResponse;
import com.codejudge.common.dto.AuthDtos.GoogleLoginRequest;
import com.codejudge.common.dto.AuthDtos.LoginRequest;
import com.codejudge.common.dto.AuthDtos.RegisterRequest;
import com.codejudge.common.dto.AuthDtos.UserProfileResponse;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    public static final String REFRESH_COOKIE_NAME = "codejudge_refresh";

    private final AuthService authService;
    private final JwtService jwtService;

    @Value("${app.auth.cookie-secure:false}")
    private boolean cookieSecure;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletResponse response
    ) {
        AuthService.AuthResult result = authService.register(request);
        setRefreshCookie(response, result.refreshToken(), Duration.ofMillis(jwtService.getRefreshTtlMs()));
        return ResponseEntity.status(HttpStatus.CREATED).body(result.response());
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response
    ) {
        AuthService.AuthResult result = authService.login(request);
        setRefreshCookie(response, result.refreshToken(), Duration.ofMillis(jwtService.getRefreshTtlMs()));
        return ResponseEntity.ok(result.response());
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> googleLogin(
            @Valid @RequestBody GoogleLoginRequest request,
            HttpServletResponse response
    ) {
        AuthService.AuthResult result = authService.googleLogin(request);
        setRefreshCookie(response, result.refreshToken(), Duration.ofMillis(jwtService.getRefreshTtlMs()));
        return ResponseEntity.ok(result.response());
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String refreshCookie,
            HttpServletResponse response
    ) {
        AuthService.AuthResult result = authService.refresh(refreshCookie);
        setRefreshCookie(response, result.refreshToken(), Duration.ofMillis(jwtService.getRefreshTtlMs()));
        return ResponseEntity.ok(result.response());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @AuthenticationPrincipal User currentUser,
            @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String refreshCookie,
            HttpServletResponse response) {
        if (currentUser != null) {
            authService.revokeTokens(currentUser);
        } else if (refreshCookie != null && !refreshCookie.isBlank()) {
            authService.revokeTokensByRefreshToken(refreshCookie);
        }
        setRefreshCookie(response, "", Duration.ZERO);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> me(@AuthenticationPrincipal User currentUser) {
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(AuthService.toProfile(currentUser));
    }

    private void setRefreshCookie(HttpServletResponse response, String value, Duration maxAge) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, value)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/api/auth")
                .maxAge(maxAge)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
