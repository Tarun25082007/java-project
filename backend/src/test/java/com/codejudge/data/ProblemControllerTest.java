package com.codejudge.data;

import com.codejudge.auth.JwtService;
import com.codejudge.auth.User;
import com.codejudge.auth.UserRepository;
import com.codejudge.common.dto.ProblemDetailResponse;
import com.codejudge.common.dto.ProblemSummaryResponse;
import com.codejudge.common.dto.TestCaseSampleResponse;
import com.codejudge.data.controller.ProblemController;
import com.codejudge.data.dto.CreateProblemRequest;
import com.codejudge.data.exception.BadRequestException;
import com.codejudge.data.exception.ResourceNotFoundException;
import com.codejudge.data.service.ProblemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProblemController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProblemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProblemService problemService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void listProblems_returns200AndJsonArray() throws Exception {
        ProblemSummaryResponse summary = new ProblemSummaryResponse(
                1L, "Target Sum", "EASY", 2000, 256, List.of("arrays"), 50.0, 2L, "UNSOLVED");
        when(problemService.getAllProblems((User) isNull(), isNull(), isNull(), isNull())).thenReturn(List.of(summary));

        mockMvc.perform(get("/api/problems"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Target Sum"))
                .andExpect(jsonPath("$[0].difficulty").value("EASY"));
    }

    @Test
    void getProblemDetails_returns200AndDetails() throws Exception {
        TestCaseSampleResponse sample = new TestCaseSampleResponse(1L, "4\n2 7 11 15\n9", "0 1");
        ProblemDetailResponse detail = new ProblemDetailResponse(
                1L, "Target Sum", "Description test", "EASY", 2000, 256,
                List.of("arrays"), "", Map.of(), 50.0, "UNSOLVED", List.of(sample)
        );

        when(problemService.getProblemById(1L, (User) null)).thenReturn(detail);

        mockMvc.perform(get("/api/problems/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Target Sum"))
                .andExpect(jsonPath("$.sampleTestCases[0].id").value(1));
    }

    @Test
    void createProblem_returns201Created() throws Exception {
        ProblemDetailResponse detail = new ProblemDetailResponse(
                2L, "New Problem", "Desc", "MEDIUM", 2000, 256,
                List.of(), "", Map.of(), 0.0, "UNSOLVED", List.of());
        when(problemService.createProblem(any(CreateProblemRequest.class))).thenReturn(detail);

        String body = """
                {
                  "title": "New Problem",
                  "description": "Desc",
                  "difficulty": "MEDIUM",
                  "timeLimitMs": 2000,
                  "memoryLimitMb": 256,
                  "testCases": [{"input": "1", "expectedOutput": "1", "sample": true}]
                }
                """;

        mockMvc.perform(post("/api/problems")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));
    }

    @Test
    void updateProblem_returns200Ok() throws Exception {
        ProblemDetailResponse detail = new ProblemDetailResponse(
                1L, "Updated", "Desc", "HARD", 3000, 256,
                List.of(), "", Map.of(), 0.0, "UNSOLVED", List.of());
        when(problemService.updateProblem(eq(1L), any(CreateProblemRequest.class))).thenReturn(detail);

        mockMvc.perform(put("/api/problems/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated\",\"description\":\"Desc\",\"difficulty\":\"HARD\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"));
    }

    @Test
    void deleteProblem_returns204NoContent() throws Exception {
        doNothing().when(problemService).deleteProblem(1L);

        mockMvc.perform(delete("/api/problems/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getProblemDetails_notFound_returns404() throws Exception {
        when(problemService.getProblemById(999L, (User) null))
                .thenThrow(new ResourceNotFoundException("Problem not found with id: 999"));

        mockMvc.perform(get("/api/problems/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createProblem_invalid_returns400() throws Exception {
        when(problemService.createProblem(any(CreateProblemRequest.class)))
                .thenThrow(new BadRequestException("Problem title is required"));

        mockMvc.perform(post("/api/problems")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
