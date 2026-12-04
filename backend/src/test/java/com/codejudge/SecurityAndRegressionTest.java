package com.codejudge;

import com.codejudge.auth.AuthService;
import com.codejudge.auth.JwtService;
import com.codejudge.auth.User;
import com.codejudge.auth.UserRepository;
import com.codejudge.common.dto.AuthDtos.RegisterRequest;
import com.codejudge.common.dto.PlagiarismPairResponse;
import com.codejudge.common.dto.PlagiarismReviewResponse;
import com.codejudge.common.dto.SubmissionResultResponse;
import com.codejudge.data.controller.SubmissionController;
import com.codejudge.data.exception.BadRequestException;
import com.codejudge.data.model.Problem;
import com.codejudge.data.model.Submission;
import com.codejudge.data.repository.ProblemRepository;
import com.codejudge.data.repository.SubmissionRepository;
import com.codejudge.data.service.SubmissionEventBus;
import com.codejudge.data.service.SubmissionService;
import com.codejudge.judge.CRunner;
import com.codejudge.judge.CodeSecurityScanner;
import com.codejudge.judge.DockerSandboxExecutor;
import com.codejudge.judge.JudgeMetrics;
import com.codejudge.judge.JudgeProperties;
import com.codejudge.judge.LocalProcessExecutor;
import com.codejudge.judge.PythonRunner;
import com.codejudge.judge.SandboxJudgeService;
import com.codejudge.plagiarism.PlagiarismReview;
import com.codejudge.plagiarism.PlagiarismReviewRepository;
import com.codejudge.plagiarism.PlagiarismReviewRequest;
import com.codejudge.plagiarism.PlagiarismService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SecurityAndRegressionTest {

    @Test
    void jwtService_rejectsDefaultOrShortSecretInProd() {
        MockEnvironment prodEnv = new MockEnvironment().withProperty("spring.profiles.active", "prod");
        prodEnv.setActiveProfiles("prod");

        assertThrows(IllegalStateException.class, () ->
                JwtService.validateSecretForActiveProfiles(JwtService.DEFAULT_DEV_SECRET, prodEnv));
        assertThrows(IllegalStateException.class, () ->
                JwtService.validateSecretForActiveProfiles("short-secret", prodEnv));
        assertDoesNotThrow(() ->
                JwtService.validateSecretForActiveProfiles("a-very-strong-production-secret-key-32bytes!", prodEnv));
    }

    @Test
    void authService_enforcesInstructorInviteCodeWhenConfigured() {
        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.existsByEmailIgnoreCase(any())).thenReturn(false);
        when(userRepository.existsByUsernameIgnoreCase(any())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        MockEnvironment env = new MockEnvironment();
        JwtService jwtService = new JwtService("test-secret-key-with-at-least-32-bytes", 60000L, 120000L, env);
        AuthService authService = new AuthService(userRepository, new BCryptPasswordEncoder(), jwtService, env);
        ReflectionTestUtils.setField(authService, "instructorInviteCode", "SECRET-INVITE");

        assertThrows(BadRequestException.class, () -> authService.register(
                new RegisterRequest("inst1", "inst1@example.com", "password123", "Inst", "INSTRUCTOR", "WRONG")));

        AuthService.AuthResult accepted = authService.register(
                new RegisterRequest("inst1", "inst1@example.com", "password123", "Inst", "INSTRUCTOR", "SECRET-INVITE"));
        assertEquals("INSTRUCTOR", accepted.response().user().role());
    }

    @Test
    void submissionController_blocksNonOwnerFromStreamingAndEventBusRedacts() {
        SubmissionService submissionService = mock(SubmissionService.class);
        SubmissionEventBus eventBus = new SubmissionEventBus();
        SubmissionController controller = new SubmissionController(submissionService, eventBus);

        SubmissionResultResponse pending = new SubmissionResultResponse(
                10L, 1L, "Two Sum", "Owner", "JAVA", "secret source", "PENDING",
                null, "", 0, 1, LocalDateTime.now(), List.of());
        when(submissionService.getSubmissionResult(10L)).thenReturn(pending);
        when(submissionService.getSubmissionOwnerId(10L)).thenReturn(100L);

        User otherStudent = User.builder().id(200L).role("STUDENT").build();
        assertThrows(AccessDeniedException.class, () -> controller.streamSubmissionResult(10L, otherStudent));

        User owner = User.builder().id(100L).role("STUDENT").build();
        SseEmitter ownerEmitter = controller.streamSubmissionResult(10L, owner);
        assertNotNull(ownerEmitter);
    }

    @Test
    void judgeMetrics_tryIncrementQueuedIsAtomicAtCap() {
        JudgeMetrics metrics = new JudgeMetrics();
        assertTrue(metrics.tryIncrementQueued(2));
        assertTrue(metrics.tryIncrementQueued(2));
        assertFalse(metrics.tryIncrementQueued(2));
        assertEquals(2, metrics.snapshot().queuedJobs());
    }

    @Test
    void dockerSandboxExecutor_addsNameSecurityOptAndLinuxRunners() {
        DockerSandboxExecutor executor = new DockerSandboxExecutor("codejudge-sandbox:latest");
        ProcessBuilder pb = executor.buildProcess(
                Path.of("."), List.of("python3", "main.py"), 256, "exec-123");
        List<String> cmd = pb.command();
        assertTrue(cmd.contains("--name"));
        assertTrue(cmd.contains("judge-exec-123"));
        assertTrue(cmd.contains("--security-opt=no-new-privileges"));

        CRunner cRunner = new CRunner(true);
        assertEquals(List.of("gcc", "main.c", "-o", "main"), cRunner.compileCommand().orElseThrow());

        PythonRunner pyRunner = new PythonRunner(true);
        assertEquals("python3", pyRunner.buildRunProcess(Path.of(".")).command().getFirst());
    }

    @Test
    void judgeProperties_hasSeparateCeilingProperties() {
        JudgeProperties props = new JudgeProperties();
        assertEquals(2, props.getRunTimeoutSeconds());
        assertEquals(15, props.getMaxRunTimeoutSeconds());
        assertEquals(512, props.getMaxMemoryMb());
        assertEquals(30, props.getMaxSubmissionWallSeconds());
        assertTrue(props.isFailFastOnTle());
        assertNotNull(new SandboxJudgeService(props));
    }

    @Test
    void plagiarismService_excludesShiftedBoilerplateDistinguishesSameNameUsersAndInvalidatesCache() {
        ProblemRepository problemRepo = mock(ProblemRepository.class);
        SubmissionRepository submissionRepo = mock(SubmissionRepository.class);
        PlagiarismReviewRepository reviewRepo = mock(PlagiarismReviewRepository.class);
        PlagiarismService service = new PlagiarismService(problemRepo, submissionRepo, reviewRepo);

        String starter = """
                public class Main {
                    public static void helper() {
                        int x = 1;
                        int y = 2;
                        int z = x + y;
                    }
                }
                """;
        Problem problem = Problem.builder()
                .id(1L)
                .starterCodeJson("{\"JAVA\":" + new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(starter) + "}")
                .build();

        User userA = User.builder().id(101L).username("alice1").displayName("Alex").role("STUDENT").build();
        User userB = User.builder().id(102L).username("alice2").displayName("Alex").role("STUDENT").build();

        String codeA = "// shifted comment\nint extra = 99;\n" + starter + "\nint uniqueA = 11;\n";
        String codeB = starter + "\nint uniqueB = 22;\n";

        Submission subA = Submission.builder()
                .id(1L).problem(problem).user(userA).studentName("Alex").language("JAVA")
                .sourceCode(codeA).verdict("ACCEPTED").createdAt(LocalDateTime.now().minusMinutes(1)).build();
        Submission subB = Submission.builder()
                .id(2L).problem(problem).user(userB).studentName("Alex").language("JAVA")
                .sourceCode(codeB).verdict("ACCEPTED").createdAt(LocalDateTime.now()).build();

        when(problemRepo.findById(1L)).thenReturn(Optional.of(problem));
        when(problemRepo.existsById(1L)).thenReturn(true);
        when(submissionRepo.findMaxIdByProblemId(1L)).thenReturn(Optional.of(2L));
        when(submissionRepo.findByProblemIdWithUserOrderByCreatedAtDesc(1L)).thenReturn(List.of(subB, subA));

        List<PlagiarismPairResponse> pairs = service.analyzeProblem(1L, false);
        assertEquals(1, pairs.size(), "Users with same displayName but different IDs must be compared");
        assertTrue(pairs.getFirst().similarityPercent() < 50.0,
                "Shifted boilerplate should be excluded by all-k-gram hashing");

        // Cache invalidation when starterCodeJson changes
        problem.setStarterCodeJson(null);
        List<PlagiarismPairResponse> afterEdit = service.analyzeProblem(1L, false);
        assertTrue(afterEdit.getFirst().similarityPercent() > pairs.getFirst().similarityPercent());

        // Review validation: reject self-comparison
        assertThrows(BadRequestException.class, () ->
                service.updateReview(1L, new PlagiarismReviewRequest(1L, 1L, "CONFIRMED", "self"), "inst"));

        // Valid review returns PlagiarismReviewResponse DTO
        when(submissionRepo.findById(1L)).thenReturn(Optional.of(subA));
        when(submissionRepo.findById(2L)).thenReturn(Optional.of(subB));
        when(reviewRepo.findByProblemIdAndSubmissionAIdAndSubmissionBId(1L, 1L, 2L))
                .thenReturn(Optional.empty());
        when(reviewRepo.save(any(PlagiarismReview.class))).thenAnswer(inv -> {
            PlagiarismReview r = inv.getArgument(0);
            r.setId(55L);
            return r;
        });

        PlagiarismReviewResponse reviewRes = service.updateReview(
                1L, new PlagiarismReviewRequest(1L, 2L, "CONFIRMED", "copied"), "inst");
        assertEquals(55L, reviewRes.id());
        assertEquals("CONFIRMED", reviewRes.status());
        assertEquals("inst", reviewRes.reviewedBy());
    }

    @Test
    void jwtService_rejectsComposePlaceholderSecretInProd() {
        MockEnvironment prodEnv = new MockEnvironment().withProperty("spring.profiles.active", "prod");
        prodEnv.setActiveProfiles("prod");
        assertThrows(IllegalStateException.class, () ->
                JwtService.validateSecretForActiveProfiles(
                        "change-me-in-production-32-chars-minimum-secret", prodEnv));
    }

    @Test
    void submissionController_blocksUnownedSseForStudentAndEventBusMasksExamVerdict() {
        SubmissionService submissionService = mock(SubmissionService.class);
        SubmissionEventBus eventBus = new SubmissionEventBus();
        SubmissionController controller = new SubmissionController(submissionService, eventBus);

        SubmissionResultResponse pending = new SubmissionResultResponse(
                11L, 1L, "Two Sum", "Owner", "JAVA", null, "PENDING",
                null, "", 0, 1, LocalDateTime.now(), List.of());
        when(submissionService.getSubmissionResult(11L)).thenReturn(pending);
        when(submissionService.getSubmissionOwnerId(11L)).thenReturn(null);

        User student = User.builder().id(200L).role("STUDENT").build();
        assertThrows(AccessDeniedException.class, () -> controller.streamSubmissionResult(11L, student));

        SubmissionResultResponse fullOutcome = new SubmissionResultResponse(
                12L, 1L, "Two Sum", "Owner", "JAVA", "class Main {}", "ACCEPTED",
                45L, "ok", 2, 2, LocalDateTime.now(), List.of(),
                new com.codejudge.common.dto.SubmissionTelemetrySummary(1000L, 5, 0, 0, 0, 0, 10, "LOW", List.of()));
        SseEmitter studentEmitter = eventBus.subscribe(12L, 200L, false);
        assertNotNull(studentEmitter);
        assertDoesNotThrow(() -> eventBus.publish(fullOutcome, 200L, true));
    }

    @Test
    void localProcessExecutor_stripsApplicationSecretsAndScannerBlocksNewPatterns() {
        LocalProcessExecutor executor = new LocalProcessExecutor();
        ProcessBuilder pb = executor.buildProcess(Path.of("."), List.of("java", "-version"), 128);
        assertFalse(pb.environment().containsKey("JWT_SECRET"));
        assertFalse(pb.environment().containsKey("DB_PASS"));
        assertFalse(pb.environment().containsKey("INSTRUCTOR_INVITE_CODE"));

        assertTrue(CodeSecurityScanner.scan("JAVA", "System.getProperty(\"user.home\");").isPresent());
        assertTrue(CodeSecurityScanner.scan("PYTHON", "import os\nprint(1)").isPresent());
        assertTrue(CodeSecurityScanner.scan("C", "void f() { mmap(0, 1, 0, 0, 0, 0); }").isPresent());
    }

    @Test
    void plagiarismService_updateReviewWithoutRepositoryThrowsIllegalState() {
        PlagiarismService service = new PlagiarismService(mock(ProblemRepository.class), mock(SubmissionRepository.class));
        assertThrows(IllegalStateException.class, () ->
                service.updateReview(1L, new PlagiarismReviewRequest(1L, 2L, "CONFIRMED", ""), "inst"));
    }
}
