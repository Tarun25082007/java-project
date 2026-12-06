package com.codejudge.auth;

import com.codejudge.common.dto.AuthDtos.AuthResponse;
import com.codejudge.common.dto.AuthDtos.GoogleLoginRequest;
import com.codejudge.common.dto.AuthDtos.LoginRequest;
import com.codejudge.common.dto.AuthDtos.RegisterRequest;
import com.codejudge.common.dto.AuthDtos.UserProfileResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void register_validPayload_returns201AndRefreshCookie() throws Exception {
        var profile = new UserProfileResponse(1L, "alice", "alice@example.com", "Alice", "STUDENT");
        var authResp = new AuthResponse("access-jwt", profile);
        when(jwtService.getRefreshTtlMs()).thenReturn(604800000L);
        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(new AuthService.AuthResult(authResp, "refresh-jwt"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"email\":\"alice@example.com\",\"password\":\"secret123\",\"displayName\":\"Alice\",\"role\":\"STUDENT\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Set-Cookie"))
                .andExpect(jsonPath("$.accessToken").value("access-jwt"))
                .andExpect(jsonPath("$.user.role").value("STUDENT"));
    }

    @Test
    void login_badCredentials_returns401() throws Exception {
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new BadCredentialsException("Invalid email or password"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"alice@example.com\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_invalidInstructorInviteCode_returns403() throws Exception {
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid instructor invite code"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"prof@example.com\",\"password\":\"secret123\",\"role\":\"INSTRUCTOR\",\"inviteCode\":\"wrong\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Invalid instructor invite code"));
    }

    @Test
    void googleLogin_validToken_returns200AndRefreshCookie() throws Exception {
        var profile = new UserProfileResponse(2L, "guser", "guser@example.com", "Google User", "STUDENT");
        var authResp = new AuthResponse("google-access-jwt", profile);
        when(jwtService.getRefreshTtlMs()).thenReturn(604800000L);
        when(authService.googleLogin(any(GoogleLoginRequest.class)))
                .thenReturn(new AuthService.AuthResult(authResp, "google-refresh-jwt"));

        mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idToken\":\"valid-google-id-token\",\"role\":\"STUDENT\"}"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Set-Cookie"))
                .andExpect(jsonPath("$.accessToken").value("google-access-jwt"))
                .andExpect(jsonPath("$.user.role").value("STUDENT"));
    }
}
