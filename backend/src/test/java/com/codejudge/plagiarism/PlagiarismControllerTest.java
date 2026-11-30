package com.codejudge.plagiarism;

import com.codejudge.auth.JwtService;
import com.codejudge.auth.UserRepository;
import com.codejudge.common.dto.PlagiarismPairResponse;
import com.codejudge.data.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PlagiarismController.class)
@AutoConfigureMockMvc(addFilters = false)
class PlagiarismControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlagiarismService plagiarismService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void getPlagiarismReport_returns200AndPairs() throws Exception {
        PlagiarismPairResponse pair = new PlagiarismPairResponse(
                10L, 11L, "Alice", "Bob", "JAVA", 92.5, "PENDING", null, 8);
        when(plagiarismService.analyzeProblem(1L, false)).thenReturn(List.of(pair));

        mockMvc.perform(get("/api/problems/1/plagiarism"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].submissionAId").value(10))
                .andExpect(jsonPath("$[0].submissionBId").value(11))
                .andExpect(jsonPath("$[0].studentA").value("Alice"))
                .andExpect(jsonPath("$[0].studentB").value("Bob"))
                .andExpect(jsonPath("$[0].similarityPercent").value(92.5));
    }

    @Test
    void getPlagiarismReport_missingProblem_returns404() throws Exception {
        when(plagiarismService.analyzeProblem(999L, false))
                .thenThrow(new ResourceNotFoundException("Problem not found with id: 999"));

        mockMvc.perform(get("/api/problems/999/plagiarism"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Problem not found with id: 999"));
    }
}
