package com.codejudge.auth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityRbacTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void unauthenticatedRequests_enforcePublicVsProtectedRoutes() throws Exception {
        mockMvc.perform(get("/api/problems")).andExpect(status().isOk());
        mockMvc.perform(post("/api/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/problems")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void studentCannotAccessInstructorEndpoints_instructorCan() throws Exception {
        User student = userRepository.findByEmailIgnoreCase("rbac_student@example.com")
                .orElseGet(() -> userRepository.save(User.builder()
                        .username("rbac_student")
                        .email("rbac_student@example.com")
                        .passwordHash("hash")
                        .displayName("RBAC Student")
                        .role("STUDENT")
                        .createdAt(LocalDateTime.now())
                        .build()));

        User instructor = userRepository.findByEmailIgnoreCase("rbac_inst@example.com")
                .orElseGet(() -> userRepository.save(User.builder()
                        .username("rbac_inst")
                        .email("rbac_inst@example.com")
                        .passwordHash("hash")
                        .displayName("RBAC Instructor")
                        .role("INSTRUCTOR")
                        .createdAt(LocalDateTime.now())
                        .build()));

        String studentToken = jwtService.generateAccessToken(student);
        String instructorToken = jwtService.generateAccessToken(instructor);

        mockMvc.perform(get("/api/admin/analytics")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/judge/metrics")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/analytics")
                        .header("Authorization", "Bearer " + instructorToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/judge/metrics")
                        .header("Authorization", "Bearer " + instructorToken))
                .andExpect(status().isOk());
    }
}
