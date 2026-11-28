package com.codejudge.data;

import com.codejudge.common.dto.SubmissionCreatedResponse;
import com.codejudge.common.dto.SubmissionRequest;
import com.codejudge.common.dto.SubmissionResultResponse;
import com.codejudge.common.dto.TestCaseResultResponse;
import com.codejudge.data.controller.SubmissionController;
import com.codejudge.data.service.SubmissionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SubmissionController.class)
class SubmissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SubmissionService submissionService;

    @Test
    void submitCode_returns201Created() throws Exception {
        SubmissionCreatedResponse response = new SubmissionCreatedResponse(42L, 1L, "Alice", "JAVA", "PENDING");
        when(submissionService.createSubmission(any(SubmissionRequest.class))).thenReturn(response);

        String jsonBody = """
                {
                  "problemId": 1,
                  "studentName": "Alice",
                  "language": "JAVA",
                  "sourceCode": "public class Main { public static void main(String[] args) {} }"
                }
                """;

        mockMvc.perform(post("/api/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.problemId").value(1))
                .andExpect(jsonPath("$.studentName").value("Alice"))
                .andExpect(jsonPath("$.verdict").value("PENDING"));
    }

    @Test
    void getSubmissionResult_returns200Ok() throws Exception {
        TestCaseResultResponse caseRes = new TestCaseResultResponse(1L, true, "ACCEPTED", 50L, "0 1", "0 1");
        SubmissionResultResponse result = new SubmissionResultResponse(
                42L, 1L, "Alice", "JAVA", "ACCEPTED", 100L, "", List.of(caseRes)
        );

        when(submissionService.getSubmissionResult(42L)).thenReturn(result);

        mockMvc.perform(get("/api/submissions/42"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.verdict").value("ACCEPTED"))
                .andExpect(jsonPath("$.executionTimeMs").value(100))
                .andExpect(jsonPath("$.testCaseResults[0].passed").value(true));
    }
}
