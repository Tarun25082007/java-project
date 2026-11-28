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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SubmissionService {

    private static final Logger log = LoggerFactory.getLogger(SubmissionService.class);

    private final SubmissionRepository submissionRepository;
    private final ProblemRepository problemRepository;
    private final JudgeExecutionManager judgeExecutionManager;

    public SubmissionService(
            SubmissionRepository submissionRepository,
            ProblemRepository problemRepository,
            JudgeExecutionManager judgeExecutionManager) {
        this.submissionRepository = submissionRepository;
        this.problemRepository = problemRepository;
        this.judgeExecutionManager = judgeExecutionManager;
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
        judgeExecutionManager.submitJob(saved.getLanguage(), saved.getSourceCode(), judgeInputs)
                .whenComplete((result, ex) -> handleJudgeCompletion(submissionId, problemTestCases, result, ex));

        return new SubmissionCreatedResponse(
                saved.getId(),
                problem.getId(),
                saved.getStudentName(),
                saved.getLanguage(),
                saved.getVerdict()
        );
    }

    @Transactional
    public void handleJudgeCompletion(
            Long submissionId,
            List<TestCase> problemTestCases,
            JudgeResult result,
            Throwable ex) {
        try {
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
                    if (outcome.testCaseIndex() >= 0 && outcome.testCaseIndex() < problemTestCases.size()) {
                        testCaseId = problemTestCases.get(outcome.testCaseIndex()).getId();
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
        } catch (Exception e) {
            log.error("Unexpected error saving judge results for submission {}", submissionId, e);
        }
    }

    @Transactional(readOnly = true)
    public SubmissionResultResponse getSubmissionResult(Long id) {
        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + id));

        List<TestCaseResultResponse> caseResponses = submission.getTestCaseResults() == null ? List.of() :
                submission.getTestCaseResults().stream()
                        .map(res -> new TestCaseResultResponse(
                                res.getTestCaseId(),
                                res.getPassed(),
                                res.getVerdict(),
                                res.getExecutionTimeMs(),
                                res.getActualOutput(),
                                res.getExpectedOutput()
                        ))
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

    @Transactional(readOnly = true)
    public List<SubmissionResultResponse> getSubmissionsByProblem(Long problemId) {
        if (!problemRepository.existsById(problemId)) {
            throw new ResourceNotFoundException("Problem not found with id: " + problemId);
        }
        return submissionRepository.findByProblemIdOrderByCreatedAtDesc(problemId).stream()
                .map(sub -> new SubmissionResultResponse(
                        sub.getId(),
                        sub.getProblem().getId(),
                        sub.getStudentName(),
                        sub.getLanguage(),
                        sub.getVerdict(),
                        sub.getExecutionTimeMs(),
                        sub.getCompileOutput(),
                        sub.getTestCaseResults() == null ? List.of() :
                                sub.getTestCaseResults().stream()
                                        .map(r -> new TestCaseResultResponse(
                                                r.getTestCaseId(),
                                                r.getPassed(),
                                                r.getVerdict(),
                                                r.getExecutionTimeMs(),
                                                r.getActualOutput(),
                                                r.getExpectedOutput()
                                        )).toList()
                ))
                .toList();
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
        if (request.sourceCode() == null || request.sourceCode().isBlank()) {
            throw new BadRequestException("Source code is required");
        }
    }
}
