package com.codejudge.data;

import com.codejudge.common.dto.ProblemDetailResponse;
import com.codejudge.common.dto.ProblemSummaryResponse;
import com.codejudge.common.dto.TestCaseSampleResponse;
import com.codejudge.data.controller.ProblemController;
import com.codejudge.data.service.ProblemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProblemController.class)
class ProblemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProblemService problemService;

    @Test
    void listProblems_returns200AndJsonArray() throws Exception {
        ProblemSummaryResponse summary = new ProblemSummaryResponse(1L, "Target Sum", "EASY", 2000, 256);
        when(problemService.getAllProblems()).thenReturn(List.of(summary));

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
                1L,
                "Target Sum",
                "Description test",
                "EASY",
                2000,
                256,
                List.of(sample)
        );

        when(problemService.getProblemById(1L)).thenReturn(detail);

        mockMvc.perform(get("/api/problems/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Target Sum"))
                .andExpect(jsonPath("$.sampleTestCases[0].id").value(1));
    }
}
