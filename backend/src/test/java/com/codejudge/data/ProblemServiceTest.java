package com.codejudge.data;

import com.codejudge.common.dto.ProblemDetailResponse;
import com.codejudge.common.dto.ProblemSummaryResponse;
import com.codejudge.data.dto.CreateProblemRequest;
import com.codejudge.data.dto.CreateTestCaseRequest;
import com.codejudge.data.exception.BadRequestException;
import com.codejudge.data.exception.ResourceNotFoundException;
import com.codejudge.data.model.Problem;
import com.codejudge.data.model.TestCase;
import com.codejudge.data.repository.ProblemRepository;
import com.codejudge.data.service.ProblemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProblemServiceTest {

    @Mock
    private ProblemRepository problemRepository;

    private ProblemService problemService;

    @BeforeEach
    void setUp() {
        problemService = new ProblemService(problemRepository);
    }

    @Test
    void getAllProblems_returnsSummaryList() {
        Problem p1 = Problem.builder()
                .id(1L)
                .title("Two Sum")
                .description("Desc")
                .difficulty("EASY")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .build();

        when(problemRepository.findAll()).thenReturn(List.of(p1));

        List<ProblemSummaryResponse> result = problemService.getAllProblems();

        assertEquals(1, result.size());
        assertEquals("Two Sum", result.get(0).title());
        assertEquals("EASY", result.get(0).difficulty());
        assertEquals(2000, result.get(0).timeLimitMs());
    }

    @Test
    void getProblemById_existingProblem_returnsDetailWithOnlySampleCases() {
        Problem p = Problem.builder()
                .id(1L)
                .title("Two Sum")
                .description("Detailed desc")
                .difficulty("EASY")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .testCases(new ArrayList<>())
                .build();

        p.addTestCase(TestCase.builder().id(101L).input("in1").expectedOutput("out1").sample(true).build());
        p.addTestCase(TestCase.builder().id(102L).input("in2").expectedOutput("out2").sample(false).build());

        when(problemRepository.findById(1L)).thenReturn(Optional.of(p));

        ProblemDetailResponse response = problemService.getProblemById(1L);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Two Sum", response.title());
        assertEquals(1, response.sampleTestCases().size());
        assertEquals(101L, response.sampleTestCases().get(0).id());
        assertEquals("in1", response.sampleTestCases().get(0).input());
    }

    @Test
    void getProblemById_notFound_throwsException() {
        when(problemRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> problemService.getProblemById(999L));
    }

    @Test
    void createProblem_validRequest_persistsAndReturnsDetail() {
        CreateProblemRequest request = new CreateProblemRequest(
                "Palindrome Number",
                "Check if x is palindrome",
                "EASY",
                1000,
                128,
                null,
                null,
                null,
                List.of(new CreateTestCaseRequest(null, "121", "true", true))
        );

        when(problemRepository.save(any(Problem.class))).thenAnswer(invocation -> {
            Problem saved = invocation.getArgument(0);
            saved.setId(10L);
            if (saved.getTestCases() != null && !saved.getTestCases().isEmpty()) {
                saved.getTestCases().get(0).setId(100L);
            }
            return saved;
        });

        ProblemDetailResponse response = problemService.createProblem(request);

        assertNotNull(response);
        assertEquals(10L, response.id());
        assertEquals("Palindrome Number", response.title());
        assertEquals(1000, response.timeLimitMs());
        assertEquals(1, response.sampleTestCases().size());
        verify(problemRepository, times(1)).save(any(Problem.class));
    }

    @Test
    void createProblem_nullTitle_throwsBadRequest() {
        CreateProblemRequest request = new CreateProblemRequest(
                "",
                "Description",
                "EASY",
                1000,
                128,
                null,
                null,
                null,
                null
        );

        assertThrows(BadRequestException.class, () -> problemService.createProblem(request));
    }

    @Test
    void deleteProblem_existingId_deletesSuccessfully() {
        when(problemRepository.existsById(1L)).thenReturn(true);
        doNothing().when(problemRepository).deleteById(1L);

        assertDoesNotThrow(() -> problemService.deleteProblem(1L));
        verify(problemRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteProblem_nonExistingId_throwsNotFound() {
        when(problemRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> problemService.deleteProblem(99L));
    }
}
