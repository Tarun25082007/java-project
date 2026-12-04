package com.codejudge.plagiarism;

import com.codejudge.auth.User;
import com.codejudge.auth.UserRepository;
import com.codejudge.common.dto.CollusionClusterResponse;
import com.codejudge.common.dto.PlagiarismPairResponse;
import com.codejudge.common.dto.SubmissionTimelineResponse;
import com.codejudge.data.model.Problem;
import com.codejudge.data.model.Submission;
import com.codejudge.data.model.TestCase;
import com.codejudge.data.repository.ProblemRepository;
import com.codejudge.data.repository.SubmissionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PlagiarismJpaIntegrationTest {

    @Autowired
    private PlagiarismService plagiarismService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProblemRepository problemRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Test
    void analyzeAndClusterAndTimeline_workWithOpenInViewFalse_andExcludeInstructors() {
        User studentA = userRepository.save(User.builder()
                .username("plag_stu_a_" + System.nanoTime())
                .email("plag_stu_a_" + System.nanoTime() + "@example.com")
                .passwordHash("hash")
                .displayName("Student A")
                .role("STUDENT")
                .createdAt(LocalDateTime.now())
                .build());
        User studentB = userRepository.save(User.builder()
                .username("plag_stu_b_" + System.nanoTime())
                .email("plag_stu_b_" + System.nanoTime() + "@example.com")
                .passwordHash("hash")
                .displayName("Student B")
                .role("STUDENT")
                .createdAt(LocalDateTime.now())
                .build());
        User instructor = userRepository.save(User.builder()
                .username("plag_inst_" + System.nanoTime())
                .email("plag_inst_" + System.nanoTime() + "@example.com")
                .passwordHash("hash")
                .displayName("Instructor Tester")
                .role("INSTRUCTOR")
                .createdAt(LocalDateTime.now())
                .build());

        Problem problem = Problem.builder()
                .title("Plagiarism JPA Test " + System.nanoTime())
                .description("Test")
                .difficulty("EASY")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .testCases(new ArrayList<>())
                .build();
        problem.addTestCase(TestCase.builder().input("1").expectedOutput("1").sample(true).build());
        problem = problemRepository.save(problem);

        String sharedCode = """
                public class Main {
                    public static void main(String[] args) {
                        int sum = 0;
                        for (int i = 0; i < 10; i++) {
                            sum += i * 2;
                        }
                        System.out.println(sum);
                    }
                }
                """;

        Submission subA = submissionRepository.save(Submission.builder()
                .problem(problem)
                .user(studentA)
                .studentName(studentA.getDisplayName())
                .language("JAVA")
                .sourceCode(sharedCode)
                .verdict("ACCEPTED")
                .createdAt(LocalDateTime.now().minusMinutes(2))
                .build());
        Submission subB = submissionRepository.save(Submission.builder()
                .problem(problem)
                .user(studentB)
                .studentName(studentB.getDisplayName())
                .language("JAVA")
                .sourceCode(sharedCode.replace("sum", "total"))
                .verdict("ACCEPTED")
                .createdAt(LocalDateTime.now().minusMinutes(1))
                .build());
        submissionRepository.save(Submission.builder()
                .problem(problem)
                .user(instructor)
                .studentName(instructor.getDisplayName())
                .language("JAVA")
                .sourceCode(sharedCode)
                .verdict("ACCEPTED")
                .createdAt(LocalDateTime.now())
                .build());

        // Executed outside any @Transactional test method with open-in-view=false
        List<PlagiarismPairResponse> pairs = plagiarismService.analyzeProblem(problem.getId(), false);
        assertEquals(1, pairs.size(), "Instructor submission must be excluded leaving only Student A vs Student B");

        List<CollusionClusterResponse> clusters = plagiarismService.detectClusters(problem.getId(), 50.0, false);
        assertFalse(clusters.isEmpty());
        assertEquals(2, clusters.getFirst().memberCount());

        SubmissionTimelineResponse timeline = plagiarismService.getPairTimelines(
                problem.getId(), subA.getId(), subB.getId());
        assertNotNull(timeline);
        assertEquals(1, timeline.attemptsA().size());
        assertEquals(1, timeline.attemptsB().size());
    }
}
