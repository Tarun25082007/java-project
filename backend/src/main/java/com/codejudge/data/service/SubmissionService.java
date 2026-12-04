package com.codejudge.data.service;

import com.codejudge.auth.User;
import com.codejudge.common.dto.LeaderboardEntryResponse;
import com.codejudge.common.dto.PageResponse;
import com.codejudge.common.dto.RunCodeRequest;
import com.codejudge.common.dto.RunCodeResponse;
import com.codejudge.common.dto.SubmissionCreatedResponse;
import com.codejudge.common.dto.SubmissionRequest;
import com.codejudge.common.dto.SubmissionResultResponse;
import com.codejudge.common.dto.SubmissionSummaryResponse;
import com.codejudge.common.dto.SubmissionTelemetrySummary;
import com.codejudge.common.dto.TestCaseResultResponse;
import com.codejudge.data.exception.BadRequestException;
import com.codejudge.data.exception.ResourceNotFoundException;
import com.codejudge.data.model.Problem;
import com.codejudge.data.model.Submission;
import com.codejudge.data.model.SubmissionTestCaseResult;
import com.codejudge.data.model.TestCase;
import com.codejudge.data.repository.ProblemRepository;
import com.codejudge.data.repository.SubmissionRepository;
import com.codejudge.judge.JudgeExecutionManager;
import com.codejudge.judge.JudgeResult;
import com.codejudge.judge.TestCaseInput;
import com.codejudge.judge.TestCaseOutcome;
import com.codejudge.labs.Lab;
import com.codejudge.labs.LabEnrollmentRepository;
import com.codejudge.labs.LabRepository;
import com.codejudge.plagiarism.IntegrityRiskCalculator;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SubmissionService {

    private static final Logger log = LoggerFactory.getLogger(SubmissionService.class);
    private static final Set<String> SUPPORTED_LANGUAGES = Set.of("JAVA", "C", "PYTHON");
    private static final String HIDDEN_IO_PLACEHOLDER = "[hidden]";
    private static final int MAX_SOURCE_CODE_BYTES = 65_536;
    private static final ObjectMapper DEFAULT_OBJECT_MAPPER = new ObjectMapper();

    private final SubmissionRepository submissionRepository;
    private final ProblemRepository problemRepository;
    private final JudgeExecutionManager judgeExecutionManager;
    private final TransactionTemplate transactionTemplate;
    private final SubmissionEventBus eventBus;
    private final LabRepository labRepository;
    private final LabEnrollmentRepository labEnrollmentRepository;
    private final ObjectMapper objectMapper;

    public SubmissionService(
            SubmissionRepository submissionRepository,
            ProblemRepository problemRepository,
            JudgeExecutionManager judgeExecutionManager) {
        this(submissionRepository, problemRepository, judgeExecutionManager, null, null, null, null);
    }

    public SubmissionService(
            SubmissionRepository submissionRepository,
            ProblemRepository problemRepository,
            JudgeExecutionManager judgeExecutionManager,
            TransactionTemplate transactionTemplate) {
        this(submissionRepository, problemRepository, judgeExecutionManager, transactionTemplate, null, null, null);
    }

    public SubmissionService(
            SubmissionRepository submissionRepository,
            ProblemRepository problemRepository,
            JudgeExecutionManager judgeExecutionManager,
            TransactionTemplate transactionTemplate,
            SubmissionEventBus eventBus) {
        this(submissionRepository, problemRepository, judgeExecutionManager, transactionTemplate, eventBus, null, null);
    }

    @Autowired
    public SubmissionService(
            SubmissionRepository submissionRepository,
            ProblemRepository problemRepository,
            JudgeExecutionManager judgeExecutionManager,
            TransactionTemplate transactionTemplate,
            SubmissionEventBus eventBus,
            LabRepository labRepository,
            LabEnrollmentRepository labEnrollmentRepository,
            ObjectMapper objectMapper) {
        this.submissionRepository = submissionRepository;
        this.problemRepository = problemRepository;
        this.judgeExecutionManager = judgeExecutionManager;
        this.transactionTemplate = transactionTemplate;
        this.eventBus = eventBus;
        this.labRepository = labRepository;
        this.labEnrollmentRepository = labEnrollmentRepository;
        this.objectMapper = objectMapper != null ? objectMapper : DEFAULT_OBJECT_MAPPER;
    }

    public SubmissionService(
            SubmissionRepository submissionRepository,
            ProblemRepository problemRepository,
            JudgeExecutionManager judgeExecutionManager,
            TransactionTemplate transactionTemplate,
            SubmissionEventBus eventBus,
            LabRepository labRepository,
            LabEnrollmentRepository labEnrollmentRepository) {
        this(submissionRepository, problemRepository, judgeExecutionManager, transactionTemplate,
                eventBus, labRepository, labEnrollmentRepository, DEFAULT_OBJECT_MAPPER);
    }

    @Transactional
    public SubmissionCreatedResponse createSubmission(SubmissionRequest request) {
        User currentUser = resolveAuthenticatedUser();
        validateSubmissionRequest(request, currentUser);

        Problem problem = problemRepository.findById(request.problemId())
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + request.problemId()));

        String normalizedLang = request.language().trim().toUpperCase();
        Long validatedLabId = validateLabConstraints(request.labId(), problem.getId(), normalizedLang, currentUser);

        String ownerName = currentUser != null
                ? currentUser.getDisplayName()
                : request.studentName().trim();

        IntegrityRiskCalculator.Assessment assessment =
                IntegrityRiskCalculator.evaluate(request.sourceCode(), request.telemetry());

        Submission.SubmissionBuilder builder = Submission.builder()
                .problem(problem)
                .user(currentUser)
                .studentName(ownerName)
                .language(normalizedLang)
                .sourceCode(request.sourceCode())
                .verdict("PENDING")
                .labId(validatedLabId)
                .createdAt(LocalDateTime.now());

        if (assessment != null) {
            builder.codingDurationMs(assessment.codingDurationMs())
                    .keystrokeCount(assessment.keystrokeCount())
                    .pasteCount(assessment.pasteCount())
                    .pastedChars(assessment.pastedChars())
                    .largestPasteChars(assessment.largestPasteChars())
                    .tabBlurCount(assessment.tabBlurCount())
                    .integrityScore(assessment.integrityScore())
                    .integrityLevel(assessment.integrityLevel())
                    .integritySignals(assessment.signalsAsCsv());
        }

        Submission submission = builder.build();

        Submission saved = submissionRepository.save(submission);

        List<TestCase> problemTestCases = new ArrayList<>(problem.getTestCases());
        List<TestCaseInput> judgeInputs = problemTestCases.stream()
                .map(tc -> new TestCaseInput(tc.getInput(), tc.getExpectedOutput()))
                .toList();

        Long submissionId = saved.getId();
        String language = saved.getLanguage();
        String sourceCode = saved.getSourceCode();
        Integer timeLimitMs = problem.getTimeLimitMs();
        Integer memoryLimitMb = problem.getMemoryLimitMb();
        String harnessCode = resolveHarnessCode(problem.getHarnessCodeJson(), language);

        Runnable dispatchTask = () -> {
            try {
                var future = harnessCode != null
                        ? judgeExecutionManager.submitJob(language, sourceCode, judgeInputs, timeLimitMs, memoryLimitMb, harnessCode)
                        : judgeExecutionManager.submitJob(language, sourceCode, judgeInputs, timeLimitMs, memoryLimitMb);
                future.whenComplete((result, ex) -> handleJudgeCompletion(submissionId, problemTestCases, result, ex));
            } catch (RejectedExecutionException ex) {
                log.warn("Judge queue rejected submission {}: {}", submissionId, ex.getMessage());
                handleJudgeCompletion(submissionId, problemTestCases, null, ex);
            }
        };

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    dispatchTask.run();
                }
            });
        } else {
            dispatchTask.run();
        }

        return new SubmissionCreatedResponse(
                saved.getId(),
                problem.getId(),
                saved.getStudentName(),
                saved.getLanguage(),
                saved.getVerdict()
        );
    }

    public void handleJudgeCompletion(
            Long submissionId,
            List<TestCase> problemTestCases,
            JudgeResult result,
            Throwable ex) {
        try {
            PublishedOutcome published;
            if (transactionTemplate != null) {
                published = transactionTemplate.execute(
                        status -> persistJudgeOutcome(submissionId, problemTestCases, result, ex));
            } else {
                published = persistJudgeOutcome(submissionId, problemTestCases, result, ex);
            }
            if (eventBus != null && published != null) {
                eventBus.publish(published.response(), published.ownerUserId(), published.maskVerdictForStudent());
            }
        } catch (Exception e) {
            log.error("Unexpected error saving judge results for submission {}", submissionId, e);
        }
    }

    private record PublishedOutcome(
            SubmissionResultResponse response,
            Long ownerUserId,
            boolean maskVerdictForStudent) {
    }

    private PublishedOutcome persistJudgeOutcome(
            Long submissionId,
            List<TestCase> problemTestCases,
            JudgeResult result,
            Throwable ex) {
        Submission submission = submissionRepository.findById(submissionId).orElse(null);
        if (submission == null) {
            log.warn("Submission {} not found when saving judge result", submissionId);
            return null;
        }
        if (!"PENDING".equals(submission.getVerdict())) {
            log.debug("Submission {} already finalized with verdict {}; skipping duplicate outcome",
                    submissionId, submission.getVerdict());
            return null;
        }

        Long ownerUserId = submission.getUser() != null ? submission.getUser().getId() : null;

        if (ex != null) {
            log.error("Judge execution threw exception for submission {}", submissionId, ex);
            boolean queueRejected = ex instanceof RejectedExecutionException;
            submission.setVerdict(queueRejected ? "SYSTEM_ERROR" : "RUNTIME_ERROR");
            submission.setCompileOutput(queueRejected
                    ? "Judge queue is currently full. Please retry shortly."
                    : "Execution failed: " + ex.getMessage());
            submission.setPassedCount(0);
            submission.setTotalCount(problemTestCases != null ? problemTestCases.size() : 0);
            Submission saved = submissionRepository.save(submission);
            Submission persisted = saved != null ? saved : submission;
            return new PublishedOutcome(
                    toSseFullResponse(persisted),
                    ownerUserId,
                    shouldMaskLabVerdict(persisted, null, null));
        }

        submission.setVerdict(result.verdict());
        submission.setExecutionTimeMs(result.executionTimeMs());
        submission.setCompileOutput(result.compileOutput() != null ? result.compileOutput() : "");

        int passedCount = 0;
        int totalCount = 0;
        if (result.testCaseResults() != null) {
            totalCount = result.testCaseResults().size();
            for (TestCaseOutcome outcome : result.testCaseResults()) {
                TestCase matchedCase = resolveTestCase(problemTestCases, outcome);
                Long testCaseId = matchedCase != null ? matchedCase.getId() : null;
                boolean isSample = matchedCase != null && matchedCase.isSample();
                if (Boolean.TRUE.equals(outcome.passed())) {
                    passedCount++;
                }

                SubmissionTestCaseResult testCaseResult = SubmissionTestCaseResult.builder()
                        .testCaseId(testCaseId)
                        .passed(outcome.passed())
                        .verdict(outcome.verdict())
                        .executionTimeMs(outcome.executionTimeMs())
                        .actualOutput(outcome.actualOutput())
                        .expectedOutput(outcome.expectedOutput())
                        .sample(isSample)
                        .build();

                submission.addTestCaseResult(testCaseResult);
            }
        }
        submission.setPassedCount(passedCount);
        submission.setTotalCount(totalCount);

        Submission saved = submissionRepository.save(submission);
        Submission persisted = saved != null ? saved : submission;
        log.info("Saved final judge outcome for submission {}: verdict={}", submissionId, result.verdict());
        return new PublishedOutcome(
                toSseFullResponse(persisted),
                ownerUserId,
                shouldMaskLabVerdict(persisted, null, null));
    }

    @Transactional(readOnly = true)
    public Long getSubmissionOwnerId(Long id) {
        return submissionRepository.findOwnerUserIdById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public SubmissionResultResponse getSubmissionResult(Long id) {
        Submission submission = submissionRepository.findByIdWithResults(id)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + id));
        User currentUser = resolveAuthenticatedUser();
        if (currentUser != null && !"INSTRUCTOR".equalsIgnoreCase(currentUser.getRole())) {
            if (submission.getUser() == null || !submission.getUser().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("You are not authorized to view this submission");
            }
        }
        return toResultResponse(submission, currentUser);
    }

    @Transactional(readOnly = true)
    public List<SubmissionResultResponse> getSubmissionsByProblem(Long problemId) {
        if (!problemRepository.existsById(problemId)) {
            throw new ResourceNotFoundException("Problem not found with id: " + problemId);
        }
        User currentUser = resolveAuthenticatedUser();
        if (currentUser == null) {
            throw new AccessDeniedException("Authentication required");
        }
        boolean isInstructor = "INSTRUCTOR".equalsIgnoreCase(currentUser.getRole());
        Long filterUserId = isInstructor ? null : currentUser.getId();
        return submissionRepository.findByProblemIdWithDetailsOrderByCreatedAtDesc(problemId, filterUserId).stream()
                .map(s -> toResultResponse(s, currentUser))
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<SubmissionSummaryResponse> getSubmissions(
            Long problemId,
            String verdict,
            String language,
            boolean mine,
            int page,
            int size) {
        User currentUser = resolveAuthenticatedUser();
        boolean isInstructor = currentUser != null && "INSTRUCTOR".equalsIgnoreCase(currentUser.getRole());
        Long filterUserId = currentUser != null && (!isInstructor || mine) ? currentUser.getId() : null;
        String normalizedVerdict = (verdict != null && !verdict.isBlank() && !"ALL".equalsIgnoreCase(verdict))
                ? verdict.trim().toUpperCase()
                : null;
        String normalizedLanguage = (language != null && !language.isBlank() && !"ALL".equalsIgnoreCase(language))
                ? language.trim().toUpperCase()
                : null;

        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(size, 100));
        Page<Submission> resultPage = submissionRepository.findFiltered(
                problemId,
                filterUserId,
                normalizedVerdict,
                normalizedLanguage,
                !isInstructor,
                LocalDateTime.now(),
                PageRequest.of(safePage, safeSize)
        );

        Map<Long, Lab> labsById = Map.of();
        if (labRepository != null) {
            List<Long> labIds = resultPage.getContent().stream()
                    .map(Submission::getLabId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
            if (!labIds.isEmpty()) {
                labsById = labRepository.findAllById(labIds).stream()
                        .collect(Collectors.toMap(Lab::getId, Function.identity()));
            }
        }

        final Map<Long, Lab> preloadedLabs = labsById;
        List<SubmissionSummaryResponse> content = resultPage.getContent().stream()
                .map(s -> toSummaryResponse(s, currentUser, preloadedLabs))
                .toList();

        return new PageResponse<>(
                content,
                resultPage.getNumber(),
                resultPage.getSize(),
                resultPage.getTotalElements(),
                resultPage.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public List<LeaderboardEntryResponse> getLeaderboard() {
        List<Object[]> rows = submissionRepository.aggregateLeaderboard(LocalDateTime.now());
        int limit = Math.min(rows.size(), 100);
        List<LeaderboardEntryResponse> entries = new ArrayList<>(limit);
        int rank = 1;
        for (int i = 0; i < limit; i++) {
            Object[] row = rows.get(i);
            Long userId = ((Number) row[0]).longValue();
            String username = (String) row[1];
            String displayName = (String) row[2];
            long solvedCount = row[3] != null ? ((Number) row[3]).longValue() : 0L;
            long totalSubmissions = row[4] != null ? ((Number) row[4]).longValue() : 0L;
            long acceptedCount = row[5] != null ? ((Number) row[5]).longValue() : 0L;
            double avgExecMs = row[6] != null ? Math.round(((Number) row[6]).doubleValue() * 10.0) / 10.0 : 0.0;
            double acceptanceRate = totalSubmissions > 0
                    ? Math.round((acceptedCount * 1000.0) / totalSubmissions) / 10.0
                    : 0.0;
            entries.add(new LeaderboardEntryResponse(
                    rank++, userId, username, displayName, solvedCount, totalSubmissions, acceptanceRate, avgExecMs
            ));
        }
        return entries;
    }

    private SubmissionSummaryResponse toSummaryResponse(
            Submission submission, User currentUser, Map<Long, Lab> preloadedLabs) {
        boolean maskVerdict = shouldMaskLabVerdict(submission, currentUser, preloadedLabs);
        int passed = submission.getPassedCount() != null ? submission.getPassedCount() : 0;
        int total = submission.getTotalCount() != null ? submission.getTotalCount() : 0;
        boolean showTelemetry = canViewTelemetry(currentUser);
        return new SubmissionSummaryResponse(
                submission.getId(),
                submission.getProblem().getId(),
                submission.getProblem().getTitle(),
                submission.getStudentName(),
                submission.getLanguage(),
                maskVerdict && !"PENDING".equalsIgnoreCase(submission.getVerdict()) ? "SUBMITTED" : submission.getVerdict(),
                maskVerdict ? null : submission.getExecutionTimeMs(),
                maskVerdict ? 0 : passed,
                maskVerdict ? 0 : total,
                submission.getCreatedAt(),
                showTelemetry ? submission.getIntegrityScore() : null,
                showTelemetry ? submission.getIntegrityLevel() : null
        );
    }

    private SubmissionResultResponse toSseFullResponse(Submission submission) {
        List<TestCaseResultResponse> caseResponses = buildCaseResponses(submission);
        int passedCount = submission.getPassedCount() != null
                ? submission.getPassedCount()
                : (int) caseResponses.stream().filter(c -> Boolean.TRUE.equals(c.passed())).count();
        int totalCount = submission.getTotalCount() != null
                ? submission.getTotalCount()
                : caseResponses.size();
        return new SubmissionResultResponse(
                submission.getId(),
                submission.getProblem() != null ? submission.getProblem().getId() : null,
                submission.getProblem() != null ? submission.getProblem().getTitle() : null,
                submission.getStudentName(),
                submission.getLanguage(),
                submission.getSourceCode(),
                submission.getVerdict(),
                submission.getExecutionTimeMs(),
                submission.getCompileOutput(),
                passedCount,
                totalCount,
                submission.getCreatedAt(),
                caseResponses,
                IntegrityRiskCalculator.toSummary(submission)
        );
    }

    private SubmissionResultResponse toResultResponse(Submission submission, User currentUser) {
        List<TestCaseResultResponse> caseResponses = buildCaseResponses(submission);

        boolean maskVerdict = shouldMaskLabVerdict(submission, currentUser, null);
        boolean canViewSource = canViewSourceCode(submission, currentUser);
        String visibleSource = canViewSource ? submission.getSourceCode() : null;
        SubmissionTelemetrySummary visibleTelemetry = canViewTelemetry(currentUser)
                ? IntegrityRiskCalculator.toSummary(submission)
                : null;
        int passedCount = submission.getPassedCount() != null
                ? submission.getPassedCount()
                : (int) caseResponses.stream().filter(c -> Boolean.TRUE.equals(c.passed())).count();
        int totalCount = submission.getTotalCount() != null
                ? submission.getTotalCount()
                : caseResponses.size();

        return new SubmissionResultResponse(
                submission.getId(),
                submission.getProblem() != null ? submission.getProblem().getId() : null,
                submission.getProblem() != null ? submission.getProblem().getTitle() : null,
                submission.getStudentName(),
                submission.getLanguage(),
                visibleSource,
                maskVerdict && !"PENDING".equalsIgnoreCase(submission.getVerdict()) ? "SUBMITTED" : submission.getVerdict(),
                maskVerdict ? null : submission.getExecutionTimeMs(),
                maskVerdict ? "" : submission.getCompileOutput(),
                maskVerdict ? 0 : passedCount,
                maskVerdict ? 0 : totalCount,
                submission.getCreatedAt(),
                maskVerdict ? List.of() : caseResponses,
                visibleTelemetry
        );
    }

    private List<TestCaseResultResponse> buildCaseResponses(Submission submission) {
        Map<Long, Boolean> sampleByTestCaseId = submission.getProblem() == null
                || submission.getProblem().getTestCases() == null
                ? Map.of()
                : submission.getProblem().getTestCases().stream()
                        .filter(tc -> tc.getId() != null)
                        .collect(Collectors.toMap(TestCase::getId, TestCase::isSample, (a, b) -> a));

        return submission.getTestCaseResults() == null ? List.of() :
                submission.getTestCaseResults().stream()
                        .map(res -> {
                            boolean isSample = (res.getTestCaseId() != null
                                    && sampleByTestCaseId.containsKey(res.getTestCaseId()))
                                    ? sampleByTestCaseId.get(res.getTestCaseId())
                                    : res.isSample();
                            return new TestCaseResultResponse(
                                    res.getTestCaseId(),
                                    res.getPassed(),
                                    res.getVerdict(),
                                    res.getExecutionTimeMs(),
                                    isSample ? res.getActualOutput() : HIDDEN_IO_PLACEHOLDER,
                                    isSample ? res.getExpectedOutput() : HIDDEN_IO_PLACEHOLDER
                            );
                        })
                        .toList();
    }

    private boolean canViewTelemetry(User currentUser) {
        return currentUser != null && "INSTRUCTOR".equalsIgnoreCase(currentUser.getRole());
    }

    private boolean canViewSourceCode(Submission submission, User currentUser) {
        if (currentUser == null) {
            return false;
        }
        if ("INSTRUCTOR".equalsIgnoreCase(currentUser.getRole())) {
            return true;
        }
        return submission.getUser() != null && submission.getUser().getId().equals(currentUser.getId());
    }

    /**
     * Runs source code against a problem's sample test cases or custom stdin without holding a DB transaction open.
     */
    public RunCodeResponse runCode(RunCodeRequest request) {
        if (request == null) {
            throw new BadRequestException("Run request cannot be null");
        }
        String normalizedLanguage = validateLanguageAndSource(request.language(), request.sourceCode());

        RunInputs inputs = transactionTemplate != null
                ? transactionTemplate.execute(status -> loadRunInputs(request, normalizedLanguage))
                : loadRunInputs(request, normalizedLanguage);

        JudgeResult result;
        try {
            var future = inputs.harnessCode() != null
                    ? judgeExecutionManager.submitJob(
                            normalizedLanguage,
                            request.sourceCode(),
                            inputs.judgeInputs(),
                            inputs.timeLimitMs(),
                            inputs.memoryLimitMb(),
                            inputs.harnessCode())
                    : judgeExecutionManager.submitJob(
                            normalizedLanguage,
                            request.sourceCode(),
                            inputs.judgeInputs(),
                            inputs.timeLimitMs(),
                            inputs.memoryLimitMb());
            result = future.join();
        } catch (CompletionException ex) {
            Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
            if (cause instanceof RuntimeException runtimeEx) {
                throw runtimeEx;
            }
            throw new IllegalStateException("Judge execution failed: " + cause.getMessage(), cause);
        }

        List<Long> trackedCaseIds = inputs.sampleTestCaseIds();
        List<TestCaseResultResponse> caseResponses = result.testCaseResults() == null ? List.of() :
                result.testCaseResults().stream()
                        .map(outcome -> {
                            int idx = outcome.testCaseIndex() - 1;
                            Long tcId = (idx >= 0 && idx < trackedCaseIds.size()) ? trackedCaseIds.get(idx) : null;
                            return new TestCaseResultResponse(
                                    tcId,
                                    outcome.passed(),
                                    outcome.verdict(),
                                    outcome.executionTimeMs(),
                                    outcome.actualOutput(),
                                    outcome.expectedOutput()
                            );
                        })
                        .toList();

        return new RunCodeResponse(
                inputs.problemId(),
                normalizedLanguage,
                result.verdict(),
                result.executionTimeMs(),
                result.compileOutput() != null ? result.compileOutput() : "",
                caseResponses
        );
    }

    private RunInputs loadRunInputs(RunCodeRequest request, String normalizedLanguage) {
        Problem problem = null;
        if (request.problemId() != null) {
            problem = problemRepository.findById(request.problemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + request.problemId()));
            validateActiveLabRunAccess(problem.getId(), resolveAuthenticatedUser());
        } else if (request.customInput() == null) {
            throw new BadRequestException("Either problemId or customInput is required");
        } else {
            User currentUser = resolveAuthenticatedUser();
            if (labRepository != null && currentUser != null && !"INSTRUCTOR".equalsIgnoreCase(currentUser.getRole())
                    && !labRepository.findActiveExamLabsForStudent(currentUser.getId(), LocalDateTime.now()).isEmpty()) {
                throw new BadRequestException("Code runner is disabled while an exam-mode lab is active");
            }
        }

        List<Long> sampleTestCaseIds = List.of();
        List<TestCaseInput> judgeInputs;
        if (request.customInput() != null) {
            judgeInputs = List.of(new TestCaseInput(request.customInput(), null));
        } else {
            List<TestCase> sampleCases = problem.getTestCases().stream()
                    .filter(TestCase::isSample)
                    .toList();
            if (sampleCases.isEmpty()) {
                throw new BadRequestException(
                        "No sample test cases available for problem " + problem.getId() + "; provide customInput");
            }
            sampleTestCaseIds = sampleCases.stream().map(TestCase::getId).toList();
            judgeInputs = sampleCases.stream()
                    .map(tc -> new TestCaseInput(tc.getInput(), tc.getExpectedOutput()))
                    .toList();
        }

        String harnessCode = problem != null
                ? resolveHarnessCode(problem.getHarnessCodeJson(), normalizedLanguage)
                : null;

        return new RunInputs(
                problem != null ? problem.getId() : null,
                problem != null ? problem.getTimeLimitMs() : null,
                problem != null ? problem.getMemoryLimitMb() : null,
                sampleTestCaseIds,
                judgeInputs,
                harnessCode
        );
    }

    private record RunInputs(
            Long problemId,
            Integer timeLimitMs,
            Integer memoryLimitMb,
            List<Long> sampleTestCaseIds,
            List<TestCaseInput> judgeInputs,
            String harnessCode
    ) {
    }

    private Long validateLabConstraints(Long labId, Long problemId, String language, User currentUser) {
        if (labRepository == null) {
            return labId;
        }
        boolean isInstructor = currentUser != null && "INSTRUCTOR".equalsIgnoreCase(currentUser.getRole());
        if (labId == null) {
            if (isInstructor || currentUser == null) {
                return null;
            }
            List<Lab> activeLabs = labRepository.findActiveLabsByProblemId(problemId, LocalDateTime.now());
            for (Lab activeLab : activeLabs) {
                boolean requiresCode = activeLab.getAccessCode() != null && !activeLab.getAccessCode().isBlank();
                if (!requiresCode && !activeLab.isHideVerdictsUntilEnd()) {
                    continue;
                }
                boolean enrolled = labEnrollmentRepository != null
                        && labEnrollmentRepository.existsByLabIdAndUserId(activeLab.getId(), currentUser.getId());
                if (enrolled) {
                    enforceLabAllowedLanguage(activeLab, language);
                    return activeLab.getId();
                }
                if (requiresCode) {
                    throw new BadRequestException(
                            "This problem is restricted to an active lab; join the lab with its access code first");
                }
                if (activeLab.isHideVerdictsUntilEnd()) {
                    enforceLabAllowedLanguage(activeLab, language);
                    return activeLab.getId();
                }
            }
            return null;
        }
        Lab lab = labRepository.findByIdWithProblems(labId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab not found with id: " + labId));

        boolean belongsToLab = lab.getProblems() != null && lab.getProblems().stream()
                .anyMatch(lp -> lp.getProblem().getId().equals(problemId));
        if (!belongsToLab) {
            throw new BadRequestException("Problem " + problemId + " is not part of lab " + labId);
        }

        enforceLabAllowedLanguage(lab, language);

        if (!isInstructor) {
            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(lab.getStartTime())) {
                throw new BadRequestException("This lab has not started yet");
            }
            if (now.isAfter(lab.getEndTime())) {
                throw new BadRequestException("This lab submission window has ended");
            }
            if (lab.getAccessCode() != null && !lab.getAccessCode().isBlank() && currentUser != null
                    && labEnrollmentRepository != null
                    && !labEnrollmentRepository.existsByLabIdAndUserId(labId, currentUser.getId())) {
                throw new BadRequestException("Please join this lab with its access code before submitting");
            }
        }
        return lab.getId();
    }

    private void validateActiveLabRunAccess(Long problemId, User currentUser) {
        if (labRepository == null || currentUser == null || "INSTRUCTOR".equalsIgnoreCase(currentUser.getRole())) {
            return;
        }
        List<Lab> activeLabs = labRepository.findActiveLabsByProblemId(problemId, LocalDateTime.now());
        for (Lab lab : activeLabs) {
            if (lab.isHideVerdictsUntilEnd()) {
                throw new BadRequestException("Code runner is disabled while an exam-mode lab is active");
            }
            boolean requiresCode = lab.getAccessCode() != null && !lab.getAccessCode().isBlank();
            if (requiresCode && (labEnrollmentRepository == null
                    || !labEnrollmentRepository.existsByLabIdAndUserId(lab.getId(), currentUser.getId()))) {
                throw new BadRequestException("Please join the active lab with its access code before running code");
            }
        }
    }

    private void enforceLabAllowedLanguage(Lab lab, String language) {
        if (lab.getAllowedLanguages() != null && !lab.getAllowedLanguages().isBlank()) {
            Set<String> allowed = java.util.Arrays.stream(lab.getAllowedLanguages().split(","))
                    .map(s -> s.trim().toUpperCase())
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toSet());
            if (!allowed.isEmpty() && !allowed.contains(language)) {
                throw new BadRequestException("Language " + language + " is not permitted in this lab");
            }
        }
    }

    private boolean shouldMaskLabVerdict(Submission submission, User currentUser, Map<Long, Lab> preloadedLabs) {
        if (submission.getLabId() == null || labRepository == null) {
            return false;
        }
        if (currentUser != null && "INSTRUCTOR".equalsIgnoreCase(currentUser.getRole())) {
            return false;
        }
        Lab lab = preloadedLabs != null
                ? preloadedLabs.get(submission.getLabId())
                : labRepository.findById(submission.getLabId()).orElse(null);
        return lab != null && lab.isHideVerdictsUntilEnd() && LocalDateTime.now().isBefore(lab.getEndTime());
    }

    private String resolveHarnessCode(String harnessCodeJson, String language) {
        if (harnessCodeJson == null || harnessCodeJson.isBlank() || language == null) {
            return null;
        }
        try {
            Map<String, String> map = objectMapper.readValue(harnessCodeJson, new TypeReference<>() {});
            String code = map.get(language.trim().toUpperCase());
            return (code != null && !code.isBlank()) ? code : null;
        } catch (Exception e) {
            log.warn("Failed to parse harnessCodeJson for language {}: {}", language, e.getMessage());
            return null;
        }
    }

    private TestCase resolveTestCase(List<TestCase> testCases, TestCaseOutcome outcome) {
        if (testCases == null) {
            return null;
        }
        int idx = outcome.testCaseIndex() - 1;
        if (idx >= 0 && idx < testCases.size()) {
            return testCases.get(idx);
        }
        return null;
    }

    private User resolveAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User user) {
            return user;
        }
        return null;
    }

    private void validateSubmissionRequest(SubmissionRequest request, User currentUser) {
        if (request == null) {
            throw new BadRequestException("Submission request cannot be null");
        }
        if (request.problemId() == null) {
            throw new BadRequestException("Problem ID is required");
        }
        if (currentUser == null && (request.studentName() == null || request.studentName().isBlank())) {
            throw new BadRequestException("Student name is required");
        }
        validateLanguageAndSource(request.language(), request.sourceCode());
    }

    private String validateLanguageAndSource(String language, String sourceCode) {
        if (language == null || language.isBlank()) {
            throw new BadRequestException("Language is required");
        }
        String normalizedLanguage = language.trim().toUpperCase();
        if (!SUPPORTED_LANGUAGES.contains(normalizedLanguage)) {
            throw new BadRequestException(
                    "Unsupported language: " + language + ". Supported languages: JAVA, C, PYTHON");
        }
        if (sourceCode == null || sourceCode.isBlank()) {
            throw new BadRequestException("Source code is required");
        }
        if (sourceCode.getBytes(StandardCharsets.UTF_8).length > MAX_SOURCE_CODE_BYTES) {
            throw new BadRequestException("Source code exceeds maximum allowed size of " + MAX_SOURCE_CODE_BYTES + " bytes");
        }
        return normalizedLanguage;
    }
}
