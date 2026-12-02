package com.codejudge.data;

import com.codejudge.common.dto.SubmissionResultResponse;
import com.codejudge.data.dto.CreateProblemRequest;
import com.codejudge.data.dto.CreateTestCaseRequest;
import com.codejudge.data.model.Problem;
import com.codejudge.data.model.Submission;
import com.codejudge.data.model.SubmissionTestCaseResult;
import com.codejudge.data.model.TestCase;
import com.codejudge.data.repository.ProblemRepository;
import com.codejudge.data.repository.SubmissionRepository;
import com.codejudge.data.service.ProblemService;
import com.codejudge.data.service.SubmissionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class SubmissionHiddenMaskingAfterEditTest {

    @Autowired
    private ProblemRepository problemRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private ProblemService problemService;

    @Autowired
    private SubmissionService submissionService;

    @Test
    void hiddenTestCasesRemainMaskedAfterProblemEdit() {
        Problem problem = Problem.builder()
                .title("Masking Test")
                .description("Test")
                .difficulty("EASY")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .build();
        TestCase sampleCase = TestCase.builder().input("1").expectedOutput("1").sample(true).build();
        TestCase hiddenCase = TestCase.builder().input("secret").expectedOutput("42").sample(false).build();
        problem.addTestCase(sampleCase);
        problem.addTestCase(hiddenCase);
        problem = problemRepository.save(problem);

        Submission sub = Submission.builder()
                .problem(problem)
                .studentName("Alice")
                .language("JAVA")
                .sourceCode("class Main {}")
                .verdict("ACCEPTED")
                .createdAt(LocalDateTime.now())
                .build();
        sub.addTestCaseResult(SubmissionTestCaseResult.builder()
                .testCaseId(sampleCase.getId())
                .passed(true)
                .verdict("ACCEPTED")
                .actualOutput("1")
                .expectedOutput("1")
                .sample(true)
                .build());
        sub.addTestCaseResult(SubmissionTestCaseResult.builder()
                .testCaseId(hiddenCase.getId())
                .passed(true)
                .verdict("ACCEPTED")
                .actualOutput("42")
                .expectedOutput("42")
                .sample(false)
                .build());
        sub = submissionRepository.save(sub);

        // Edit problem and replace test cases with completely new IDs
        problemService.updateProblem(problem.getId(), new CreateProblemRequest(
                "Masking Test Updated",
                "Updated",
                "EASY",
                2000,
                256,
                List.of(),
                "",
                null,
                List.of(new CreateTestCaseRequest(null, "new", "newOut", true))
        ));

        SubmissionResultResponse res = submissionService.getSubmissionResult(sub.getId());
        assertEquals(2, res.testCaseResults().size());
        assertEquals("1", res.testCaseResults().get(0).expectedOutput());
        assertEquals("[hidden]", res.testCaseResults().get(1).actualOutput());
        assertEquals("[hidden]", res.testCaseResults().get(1).expectedOutput());
    }

    @Test
    void flippingSampleTrueToFalseImmediatelyMasksHistoricalOutputs() {
        Problem problem = Problem.builder()
                .title("Flip Sample Test")
                .description("Test")
                .difficulty("EASY")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .build();
        TestCase tc = TestCase.builder().input("1").expectedOutput("secret-out").sample(true).build();
        problem.addTestCase(tc);
        problem = problemRepository.save(problem);

        Submission sub = Submission.builder()
                .problem(problem)
                .studentName("Alice")
                .language("JAVA")
                .sourceCode("class Main {}")
                .verdict("ACCEPTED")
                .createdAt(LocalDateTime.now())
                .build();
        sub.addTestCaseResult(SubmissionTestCaseResult.builder()
                .testCaseId(tc.getId())
                .passed(true)
                .verdict("ACCEPTED")
                .actualOutput("secret-out")
                .expectedOutput("secret-out")
                .sample(true)
                .build());
        sub = submissionRepository.save(sub);

        problemService.updateProblem(problem.getId(), new CreateProblemRequest(
                "Flip Sample Test",
                "Test",
                "EASY",
                2000,
                256,
                List.of(),
                "",
                null,
                List.of(new CreateTestCaseRequest(tc.getId(), "1", "secret-out", false))
        ));

        SubmissionResultResponse res = submissionService.getSubmissionResult(sub.getId());
        assertEquals(1, res.testCaseResults().size());
        assertEquals("[hidden]", res.testCaseResults().getFirst().actualOutput());
        assertEquals("[hidden]", res.testCaseResults().getFirst().expectedOutput());
    }
}
