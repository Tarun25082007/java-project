package com.codejudge.data;

import com.codejudge.auth.JwtService;
import com.codejudge.auth.UserRepository;
import com.codejudge.common.dto.PageResponse;
import com.codejudge.common.dto.RunCodeRequest;
import com.codejudge.common.dto.RunCodeResponse;
import com.codejudge.common.dto.SubmissionCreatedResponse;
import com.codejudge.common.dto.SubmissionRequest;
import com.codejudge.common.dto.SubmissionResultResponse;
import com.codejudge.common.dto.SubmissionSummaryResponse;
import com.codejudge.common.dto.TestCaseResultResponse;
import com.codejudge.data.controller.SubmissionController;
import com.codejudge.data.exception.BadRequestException;
import com.codejudge.data.exception.ResourceNotFoundException;
import com.codejudge.data.service.SubmissionEventBus;
import com.codejudge.data.service.SubmissionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SubmissionController.class)
@AutoConfigureMockMvc(addFilters = false)
class SubmissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SubmissionService submissionService;

    @MockitoBean
    private SubmissionEventBus eventBus;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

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
                42L, 1L, "Two Sum", "Alice", "JAVA", "code", "ACCEPTED", 100L, "", 1, 1, LocalDateTime.now(), List.of(caseRes)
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

    @Test
    void getSubmissions_globalAndByProblem_returns200Ok() throws Exception {
        SubmissionSummaryResponse item = new SubmissionSummaryResponse(
                42L, 1L, "Two Sum", "Alice", "JAVA", "ACCEPTED", 80L, 2, 2, LocalDateTime.now());
        PageResponse<SubmissionSummaryResponse> page = new PageResponse<>(List.of(item), 0, 20, 1, 1);

        when(submissionService.getSubmissions(isNull(), isNull(), isNull(), eq(false), eq(0), eq(20)))
                .thenReturn(page);
        when(submissionService.getSubmissions(eq(1L), isNull(), isNull(), eq(false), eq(0), eq(20)))
                .thenReturn(page);

        mockMvc.perform(get("/api/submissions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(42));

        mockMvc.perform(get("/api/submissions").param("problemId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].problemId").value(1));
    }

    @Test
    void getSubmissionResult_notFound_returns404() throws Exception {
        when(submissionService.getSubmissionResult(999L))
                .thenThrow(new ResourceNotFoundException("Submission not found with id: 999"));

        mockMvc.perform(get("/api/submissions/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void submitCode_badRequest_returns400() throws Exception {
        when(submissionService.createSubmission(any(SubmissionRequest.class)))
                .thenThrow(new BadRequestException("Unsupported language: RUST"));

        mockMvc.perform(post("/api/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"problemId\":1,\"studentName\":\"Alice\",\"language\":\"RUST\",\"sourceCode\":\"fn main(){}\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void runCode_returns200Ok() throws Exception {
        TestCaseResultResponse caseRes = new TestCaseResultResponse(1L, true, "ACCEPTED", 25L, "0 1", "0 1");
        RunCodeResponse response = new RunCodeResponse(1L, "JAVA", "ACCEPTED", 25L, "", List.of(caseRes));
        when(submissionService.runCode(any(RunCodeRequest.class))).thenReturn(response);

        String jsonBody = """
                {
                  "problemId": 1,
                  "language": "JAVA",
                  "sourceCode": "public class Main { public static void main(String[] args) {} }"
                }
                """;

        mockMvc.perform(post("/api/submissions/run")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.problemId").value(1))
                .andExpect(jsonPath("$.verdict").value("ACCEPTED"))
                .andExpect(jsonPath("$.testCaseResults[0].actualOutput").value("0 1"));
    }
}
