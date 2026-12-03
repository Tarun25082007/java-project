package com.codejudge.data;

import com.codejudge.auth.User;
import com.codejudge.common.dto.SubmissionCreatedResponse;
import com.codejudge.common.dto.SubmissionRequest;
import com.codejudge.common.dto.SubmissionResultResponse;
import com.codejudge.common.dto.SubmissionTelemetryRequest;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import com.codejudge.data.exception.BadRequestException;
import com.codejudge.data.exception.ResourceNotFoundException;
import com.codejudge.data.model.Problem;
import com.codejudge.data.model.Submission;
import com.codejudge.data.model.TestCase;
import com.codejudge.data.repository.ProblemRepository;
import com.codejudge.data.repository.SubmissionRepository;
import com.codejudge.data.service.SubmissionService;
import com.codejudge.judge.JudgeExecutionManager;
import com.codejudge.judge.JudgeResult;
import com.codejudge.judge.TestCaseOutcome;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceTest {

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private ProblemRepository problemRepository;

    @Mock
    private JudgeExecutionManager judgeExecutionManager;

    private SubmissionService submissionService;

    @BeforeEach
    void setUp() {
        submissionService = new SubmissionService(submissionRepository, problemRepository, judgeExecutionManager);
    }

    @Test
    void createSubmission_validRequest_persistsPendingAndTriggersJudge() {
        Problem problem = Problem.builder()
                .id(1L)
                .title("Two Sum")
                .description("Desc")
                .difficulty("EASY")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .testCases(new ArrayList<>())
                .build();
        problem.addTestCase(TestCase.builder().id(10L).input("input1").expectedOutput("output1").sample(true).build());

        when(problemRepository.findById(1L)).thenReturn(Optional.of(problem));

        when(submissionRepository.save(any(Submission.class))).thenAnswer(invocation -> {
            Submission s = invocation.getArgument(0);
            if (s.getId() == null) {
                s.setId(42L);
            }
            return s;
        });

        when(judgeExecutionManager.submitJob(anyString(), anyString(), anyList(), any(), any()))
                .thenReturn(new CompletableFuture<>());

        SubmissionRequest request = new SubmissionRequest(1L, "Alice", "JAVA", "class Main {}");

        SubmissionCreatedResponse response = submissionService.createSubmission(request);

        assertNotNull(response);
        assertEquals(42L, response.id());
        assertEquals(1L, response.problemId());
        assertEquals("Alice", response.studentName());
        assertEquals("JAVA", response.language());
        assertEquals("PENDING", response.verdict());

        verify(submissionRepository, times(1)).save(any(Submission.class));
        verify(judgeExecutionManager, times(1))
                .submitJob(eq("JAVA"), eq("class Main {}"), anyList(), eq(2000), eq(256));
    }

    @Test
    void createSubmission_problemNotFound_throwsResourceNotFound() {
        when(problemRepository.findById(999L)).thenReturn(Optional.empty());

        SubmissionRequest request = new SubmissionRequest(999L, "Alice", "JAVA", "class Main {}");

        assertThrows(ResourceNotFoundException.class, () -> submissionService.createSubmission(request));
        verify(judgeExecutionManager, never()).submitJob(anyString(), anyString(), anyList(), any(), any());
    }

    @Test
    void createSubmission_invalidRequest_throwsBadRequest() {
        SubmissionRequest request = new SubmissionRequest(1L, "", "JAVA", "code");
        assertThrows(BadRequestException.class, () -> submissionService.createSubmission(request));

        SubmissionRequest nullCode = new SubmissionRequest(1L, "Alice", "JAVA", null);
        assertThrows(BadRequestException.class, () -> submissionService.createSubmission(nullCode));

        SubmissionRequest unsupportedLang = new SubmissionRequest(1L, "Alice", "RUST", "fn main() {}");
        assertThrows(BadRequestException.class, () -> submissionService.createSubmission(unsupportedLang));
    }

    @Test
    void handleJudgeCompletion_success_updatesVerdictAndTestCases() {
        Submission submission = Submission.builder()
                .id(42L)
                .studentName("Alice")
                .language("JAVA")
                .verdict("PENDING")
                .createdAt(LocalDateTime.now())
                .testCaseResults(new ArrayList<>())
                .build();

        when(submissionRepository.findById(42L)).thenReturn(Optional.of(submission));

        TestCase tc1 = TestCase.builder().id(101L).input("in1").expectedOutput("out1").sample(true).build();
        TestCase tc2 = TestCase.builder().id(102L).input("in2").expectedOutput("out2").sample(false).build();
        List<TestCase> testCases = List.of(tc1, tc2);

        TestCaseOutcome outcome1 = new TestCaseOutcome(1, true, "ACCEPTED", 45L, "out1", "out1");
        TestCaseOutcome outcome2 = new TestCaseOutcome(2, true, "ACCEPTED", 50L, "out2", "out2");
        JudgeResult judgeResult = new JudgeResult("ACCEPTED", 95L, "", List.of(outcome1, outcome2));

        submissionService.handleJudgeCompletion(42L, testCases, judgeResult, null);

        assertEquals("ACCEPTED", submission.getVerdict());
        assertEquals(95L, submission.getExecutionTimeMs());
        assertEquals(2, submission.getTestCaseResults().size());
        assertEquals(101L, submission.getTestCaseResults().get(0).getTestCaseId());
        assertEquals(102L, submission.getTestCaseResults().get(1).getTestCaseId());
        assertTrue(submission.getTestCaseResults().get(0).getPassed());
        verify(submissionRepository, times(1)).save(submission);
    }

    @Test
    void handleJudgeCompletion_withException_updatesVerdictToRuntimeError() {
        Submission submission = Submission.builder()
                .id(42L)
                .verdict("PENDING")
                .createdAt(LocalDateTime.now())
                .build();

        when(submissionRepository.findById(42L)).thenReturn(Optional.of(submission));

        submissionService.handleJudgeCompletion(42L, List.of(), null, new RuntimeException("Compilation process killed"));

        assertEquals("RUNTIME_ERROR", submission.getVerdict());
        assertTrue(submission.getCompileOutput().contains("Compilation process killed"));
        verify(submissionRepository, times(1)).save(submission);
    }

    @Test
    void getSubmissionResult_found_returnsMappedResponse() {
        Problem problem = Problem.builder().id(1L).build();
        Submission submission = Submission.builder()
                .id(42L)
                .problem(problem)
                .studentName("Alice")
                .language("JAVA")
                .verdict("ACCEPTED")
                .executionTimeMs(120L)
                .compileOutput("")
                .testCaseResults(new ArrayList<>())
                .build();

        when(submissionRepository.findByIdWithResults(42L)).thenReturn(Optional.of(submission));

        SubmissionResultResponse response = submissionService.getSubmissionResult(42L);

        assertNotNull(response);
        assertEquals(42L, response.id());
        assertEquals(1L, response.problemId());
        assertEquals("Alice", response.studentName());
        assertEquals("ACCEPTED", response.verdict());
        assertEquals(120L, response.executionTimeMs());
    }

    @Test
    void getSubmissionResult_notFound_throwsResourceNotFound() {
        when(submissionRepository.findByIdWithResults(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> submissionService.getSubmissionResult(999L));
    }

    @Test
    void createSubmission_withTelemetry_persistsRiskAndRedactsForStudent() {
        Problem problem = Problem.builder()
                .id(1L).title("Two Sum").description("Desc").difficulty("EASY")
                .timeLimitMs(2000).memoryLimitMb(256).testCases(new ArrayList<>()).build();
        when(problemRepository.findById(1L)).thenReturn(Optional.of(problem));
        when(submissionRepository.save(any(Submission.class))).thenAnswer(inv -> {
            Submission s = inv.getArgument(0);
            s.setId(77L);
            return s;
        });
        when(judgeExecutionManager.submitJob(anyString(), anyString(), anyList(), any(), any()))
                .thenReturn(new CompletableFuture<>());

        String longCode = "import java.util.*; public class Main { public static void main(String[] args) { "
                + "int a = 1; int b = 2; int c = a + b; System.out.println(c); } }";
        SubmissionTelemetryRequest telemetry = new SubmissionTelemetryRequest(
                8_000L, 3, 1, 140, 140, 2);

        User student = User.builder().id(10L).username("alice").displayName("Alice").role("STUDENT").build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(student, null, List.of()));
        try {
            submissionService.createSubmission(new SubmissionRequest(1L, "Alice", "JAVA", longCode, telemetry));

            ArgumentCaptor<Submission> captor = ArgumentCaptor.forClass(Submission.class);
            verify(submissionRepository).save(captor.capture());
            Submission saved = captor.getValue();
            assertNotNull(saved.getIntegrityScore());
            assertEquals("HIGH", saved.getIntegrityLevel());
            assertTrue(saved.getIntegritySignals().contains("LARGE_PASTE"));

            when(submissionRepository.findByIdWithResults(77L)).thenReturn(Optional.of(saved));
            SubmissionResultResponse studentView = submissionService.getSubmissionResult(77L);
            assertNull(studentView.telemetry(), "Students must not see integrity telemetry");

            User instructor = User.builder().id(1L).username("prof").displayName("Prof").role("INSTRUCTOR").build();
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(instructor, null, List.of()));
            SubmissionResultResponse instructorView = submissionService.getSubmissionResult(77L);
            assertNotNull(instructorView.telemetry());
            assertEquals("HIGH", instructorView.telemetry().integrityLevel());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
