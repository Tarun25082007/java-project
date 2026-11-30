package com.codejudge.data.service;

import com.codejudge.common.dto.SubmissionCreatedResponse;
import com.codejudge.common.dto.SubmissionRequest;
import com.codejudge.common.dto.SubmissionResultResponse;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.RejectedExecutionException;
import java.util.stream.Collectors;

@Service
public class SubmissionService {

    private static final Logger log = LoggerFactory.getLogger(SubmissionService.class);
    private static final Set<String> SUPPORTED_LANGUAGES = Set.of("JAVA", "C", "PYTHON");
    private static final String HIDDEN_IO_PLACEHOLDER = "[hidden]";

    private final SubmissionRepository submissionRepository;
    private final ProblemRepository problemRepository;
    private final JudgeExecutionManager judgeExecutionManager;
    private final TransactionTemplate transactionTemplate;

    public SubmissionService(
            SubmissionRepository submissionRepository,
            ProblemRepository problemRepository,
            JudgeExecutionManager judgeExecutionManager) {
        this(submissionRepository, problemRepository, judgeExecutionManager, null);
    }

    @Autowired
    public SubmissionService(
            SubmissionRepository submissionRepository,
            ProblemRepository problemRepository,
            JudgeExecutionManager judgeExecutionManager,
            TransactionTemplate transactionTemplate) {
        this.submissionRepository = submissionRepository;
        this.problemRepository = problemRepository;
        this.judgeExecutionManager = judgeExecutionManager;
        this.transactionTemplate = transactionTemplate;
    }

    @Transactional
    public SubmissionCreatedResponse createSubmission(SubmissionRequest request) {
        validateSubmissionRequest(request);

        Problem problem = problemRepository.findById(request.problemId())
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + request.problemId()));

        Submission submission = Submission.builder()
                .problem(problem)
                .studentName(request.studentName().trim())
                .language(request.language().trim().toUpperCase())
                .sourceCode(request.sourceCode())
                .verdict("PENDING")
                .createdAt(LocalDateTime.now())
                .build();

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

        Runnable dispatchTask = () -> {
            try {
                judgeExecutionManager.submitJob(language, sourceCode, judgeInputs, timeLimitMs, memoryLimitMb)
                        .whenComplete((result, ex) -> handleJudgeCompletion(submissionId, problemTestCases, result, ex));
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
            if (transactionTemplate != null) {
                transactionTemplate.executeWithoutResult(
                        status -> persistJudgeOutcome(submissionId, problemTestCases, result, ex));
            } else {
                persistJudgeOutcome(submissionId, problemTestCases, result, ex);
            }
        } catch (Exception e) {
            log.error("Unexpected error saving judge results for submission {}", submissionId, e);
        }
    }

    private void persistJudgeOutcome(
            Long submissionId,
            List<TestCase> problemTestCases,
            JudgeResult result,
            Throwable ex) {
        Submission submission = submissionRepository.findById(submissionId).orElse(null);
        if (submission == null) {
            log.warn("Submission {} not found when saving judge result", submissionId);
            return;
        }

        if (ex != null) {
            log.error("Judge execution threw exception for submission {}", submissionId, ex);
            submission.setVerdict("RUNTIME_ERROR");
            submission.setCompileOutput("Execution failed: " + ex.getMessage());
            submissionRepository.save(submission);
            return;
        }

        submission.setVerdict(result.verdict());
        submission.setExecutionTimeMs(result.executionTimeMs());
        submission.setCompileOutput(result.compileOutput() != null ? result.compileOutput() : "");

        if (result.testCaseResults() != null) {
            for (TestCaseOutcome outcome : result.testCaseResults()) {
                Long testCaseId = null;
                int idx = outcome.testCaseIndex() - 1;
                if (idx >= 0 && idx < problemTestCases.size()) {
                    testCaseId = problemTestCases.get(idx).getId();
                }

                SubmissionTestCaseResult testCaseResult = SubmissionTestCaseResult.builder()
                        .testCaseId(testCaseId)
                        .passed(outcome.passed())
                        .verdict(outcome.verdict())
                        .executionTimeMs(outcome.executionTimeMs())
                        .actualOutput(outcome.actualOutput())
                        .expectedOutput(outcome.expectedOutput())
                        .build();

                submission.addTestCaseResult(testCaseResult);
            }
        }

        submissionRepository.save(submission);
        log.info("Saved final judge outcome for submission {}: verdict={}", submissionId, result.verdict());
    }

    @Transactional(readOnly = true)
    public SubmissionResultResponse getSubmissionResult(Long id) {
        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + id));
        return toResultResponse(submission);
    }

    @Transactional(readOnly = true)
    public List<SubmissionResultResponse> getSubmissionsByProblem(Long problemId) {
        if (!problemRepository.existsById(problemId)) {
            throw new ResourceNotFoundException("Problem not found with id: " + problemId);
        }
        return submissionRepository.findByProblemIdOrderByCreatedAtDesc(problemId).stream()
                .map(this::toResultResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SubmissionResultResponse> getAllSubmissions() {
        return submissionRepository.findTop100ByOrderByCreatedAtDesc().stream()
                .map(this::toResultResponse)
                .toList();
    }

    private SubmissionResultResponse toResultResponse(Submission submission) {
        Map<Long, Boolean> sampleByTestCaseId = submission.getProblem() == null
                || submission.getProblem().getTestCases() == null
                ? Map.of()
                : submission.getProblem().getTestCases().stream()
                        .filter(tc -> tc.getId() != null)
                        .collect(Collectors.toMap(TestCase::getId, TestCase::isSample, (a, b) -> a));

        List<TestCaseResultResponse> caseResponses = submission.getTestCaseResults() == null ? List.of() :
                submission.getTestCaseResults().stream()
                        .map(res -> {
                            boolean isSample = res.getTestCaseId() == null
                                    || sampleByTestCaseId.getOrDefault(res.getTestCaseId(), true);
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

        return new SubmissionResultResponse(
                submission.getId(),
                submission.getProblem().getId(),
                submission.getStudentName(),
                submission.getLanguage(),
                submission.getVerdict(),
                submission.getExecutionTimeMs(),
                submission.getCompileOutput(),
                caseResponses
        );
    }

    private void validateSubmissionRequest(SubmissionRequest request) {
        if (request == null) {
            throw new BadRequestException("Submission request cannot be null");
        }
        if (request.problemId() == null) {
            throw new BadRequestException("Problem ID is required");
        }
        if (request.studentName() == null || request.studentName().isBlank()) {
            throw new BadRequestException("Student name is required");
        }
        if (request.language() == null || request.language().isBlank()) {
            throw new BadRequestException("Language is required");
        }
        String normalizedLanguage = request.language().trim().toUpperCase();
        if (!SUPPORTED_LANGUAGES.contains(normalizedLanguage)) {
            throw new BadRequestException(
                    "Unsupported language: " + request.language() + ". Supported languages: JAVA, C, PYTHON");
        }
        if (request.sourceCode() == null || request.sourceCode().isBlank()) {
            throw new BadRequestException("Source code is required");
        }
    }
}
