package com.codejudge.common.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank @Size(min = 3, max = 64) String username,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, max = 128) String password,
            @NotBlank @Size(min = 1, max = 128) String displayName,
            String role,
            String inviteCode
    ) {
        public RegisterRequest(String username, String email, String password, String displayName, String role) {
            this(username, email, password, displayName, role, null);
        }
    }

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password,
            String role,
            String inviteCode
    ) {
        public LoginRequest(String email, String password) {
            this(email, password, null, null);
        }
    }

    public record GoogleLoginRequest(
            @NotBlank String idToken,
            String role,
            String inviteCode
    ) {
        public GoogleLoginRequest(String idToken, String role) {
            this(idToken, role, null);
        }
    }

    public record UserProfileResponse(
            Long id,
            String username,
            String email,
            String displayName,
            String role
    ) {
    }

    public record AuthResponse(
            String accessToken,
            UserProfileResponse user
    ) {
    }
}
