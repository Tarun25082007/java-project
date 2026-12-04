package com.codejudge.plagiarism;

import com.codejudge.common.dto.CollusionClusterResponse;
import com.codejudge.common.dto.PlagiarismPairResponse;
import com.codejudge.common.dto.SubmissionTimelineResponse;
import com.codejudge.data.exception.ResourceNotFoundException;
import com.codejudge.data.model.Problem;
import com.codejudge.data.model.Submission;
import com.codejudge.data.repository.ProblemRepository;
import com.codejudge.data.repository.SubmissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlagiarismServiceTest {

    @Mock
    private ProblemRepository problemRepository;

    @Mock
    private SubmissionRepository submissionRepository;

    private PlagiarismService plagiarismService;

    @BeforeEach
    void setUp() {
        plagiarismService = new PlagiarismService(problemRepository, submissionRepository);
    }

    @Test
    void analyzeProblem_identicalCode_returns100Percent() {
        String code = """
                public class Main {
                    public static void main(String[] args) {
                        int sum = 0;
                        for (int i = 0; i < 10; i++) {
                            sum += i;
                        }
                        System.out.println(sum);
                    }
                }
                """;
        Problem problem = Problem.builder().id(1L).build();
        Submission subA = Submission.builder()
                .id(10L).problem(problem).studentName("Alice").language("JAVA")
                .sourceCode(code).verdict("ACCEPTED").createdAt(LocalDateTime.now().minusMinutes(5)).build();
        Submission subB = Submission.builder()
                .id(11L).problem(problem).studentName("Bob").language("JAVA")
                .sourceCode(code).verdict("ACCEPTED").createdAt(LocalDateTime.now()).build();

        when(problemRepository.findById(1L)).thenReturn(java.util.Optional.of(problem));
        when(submissionRepository.findByProblemIdWithUserOrderByCreatedAtDesc(1L)).thenReturn(List.of(subB, subA));

        List<PlagiarismPairResponse> pairs = plagiarismService.analyzeProblem(1L);

        assertEquals(1, pairs.size());
        assertEquals(10L, pairs.getFirst().submissionAId());
        assertEquals(11L, pairs.getFirst().submissionBId());
        assertEquals(100.0, pairs.getFirst().similarityPercent());
    }

    @Test
    void analyzeProblem_renamedVariablesAndComments_returnsHighSimilarity() {
        String codeA = """
                public class Main {
                    public static void main(String[] args) {
                        int total = 0;
                        for (int idx = 1; idx <= 100; idx++) {
                            if (idx % 2 == 0) {
                                total += idx;
                            }
                        }
                        System.out.println(total);
                    }
                }
                """;
        String codeB = """
                // Copied and renamed
                public class Main {
                    public static void main(String[] params) {
                        /* accumulator */
                        int acc = 0;
                        for (int k = 1; k <= 100; k++) {
                            if (k % 2 == 0) {
                                acc += k;
                            }
                        }
                        System.out.println(acc);
                    }
                }
                """;
        Problem problem = Problem.builder().id(1L).build();
        Submission subA = Submission.builder()
                .id(1L).problem(problem).studentName("Alice").language("JAVA")
                .sourceCode(codeA).verdict("ACCEPTED").createdAt(LocalDateTime.now().minusMinutes(2)).build();
        Submission subB = Submission.builder()
                .id(2L).problem(problem).studentName("Bob").language("JAVA")
                .sourceCode(codeB).verdict("ACCEPTED").createdAt(LocalDateTime.now()).build();

        when(problemRepository.findById(1L)).thenReturn(java.util.Optional.of(problem));
        when(submissionRepository.findByProblemIdWithUserOrderByCreatedAtDesc(1L)).thenReturn(List.of(subB, subA));

        List<PlagiarismPairResponse> pairs = plagiarismService.analyzeProblem(1L);

        assertEquals(1, pairs.size());
        assertTrue(pairs.getFirst().similarityPercent() >= 80.0,
                "Expected >= 80.0 but got " + pairs.getFirst().similarityPercent());
    }

    @Test
    void analyzeProblem_distinctAlgorithms_returnsLowSimilarity() {
        String codeA = """
                public class Main {
                    public static void main(String[] args) {
                        int n = 10;
                        int a = 0, b = 1;
                        while (n-- > 0) {
                            int next = a + b;
                            a = b;
                            b = next;
                        }
                        System.out.println(a);
                    }
                }
                """;
        String codeB = """
                import java.util.*;
                public class Main {
                    public static void main(String[] args) {
                        Scanner sc = new Scanner(System.in);
                        String line = sc.nextLine();
                        StringBuilder sb = new StringBuilder(line);
                        sb.reverse();
                        System.out.println(sb.toString().toUpperCase());
                    }
                }
                """;
        Problem problem = Problem.builder().id(1L).build();
        Submission subA = Submission.builder()
                .id(1L).problem(problem).studentName("Alice").language("JAVA")
                .sourceCode(codeA).verdict("ACCEPTED").createdAt(LocalDateTime.now()).build();
        Submission subB = Submission.builder()
                .id(2L).problem(problem).studentName("Charlie").language("JAVA")
                .sourceCode(codeB).verdict("ACCEPTED").createdAt(LocalDateTime.now()).build();

        when(problemRepository.findById(1L)).thenReturn(java.util.Optional.of(problem));
        when(submissionRepository.findByProblemIdWithUserOrderByCreatedAtDesc(1L)).thenReturn(List.of(subB, subA));

        List<PlagiarismPairResponse> pairs = plagiarismService.analyzeProblem(1L);

        assertEquals(1, pairs.size());
        assertTrue(pairs.getFirst().similarityPercent() < 40.0,
                "Expected < 40.0 but got " + pairs.getFirst().similarityPercent());
    }

    @Test
    void analyzeProblem_sameStudentMultipleSubmissions_excludesSameStudentPairs() {
        Problem problem = Problem.builder().id(1L).build();
        Submission olderAlice = Submission.builder()
                .id(1L).problem(problem).studentName("Alice").language("JAVA")
                .sourceCode("public class Main { public static void main(String[] a) { System.out.println(1); } }")
                .verdict("WRONG_ANSWER").createdAt(LocalDateTime.now().minusMinutes(10)).build();
        Submission newerAlice = Submission.builder()
                .id(2L).problem(problem).studentName("alice").language("JAVA")
                .sourceCode("public class Main { public static void main(String[] a) { System.out.println(2); } }")
                .verdict("ACCEPTED").createdAt(LocalDateTime.now()).build();

        when(problemRepository.findById(1L)).thenReturn(java.util.Optional.of(problem));
        when(submissionRepository.findByProblemIdWithUserOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(newerAlice, olderAlice));

        List<PlagiarismPairResponse> pairs = plagiarismService.analyzeProblem(1L);

        assertTrue(pairs.isEmpty());
    }

    @Test
    void analyzeProblem_nonExistentProblem_throwsResourceNotFound() {
        when(problemRepository.findById(999L)).thenReturn(java.util.Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> plagiarismService.analyzeProblem(999L));
    }

    @Test
    void analyzeProblem_includesBehavioralTelemetryAndCombinedRisk() {
        String code = """
                public class Main {
                    public static void main(String[] args) {
                        int sum = 0;
                        for (int i = 0; i < 10; i++) {
                            sum += i;
                        }
                        System.out.println(sum);
                    }
                }
                """;
        Problem problem = Problem.builder().id(1L).build();
        Submission subA = Submission.builder()
                .id(10L).problem(problem).studentName("Alice").language("JAVA")
                .sourceCode(code).verdict("ACCEPTED").createdAt(LocalDateTime.now().minusMinutes(5))
                .codingDurationMs(12_000L).keystrokeCount(4).pasteCount(1).pastedChars(150)
                .largestPasteChars(150).tabBlurCount(3).integrityScore(80).integrityLevel("HIGH")
                .integritySignals("LARGE_PASTE,MINIMAL_TYPING").build();
        Submission subB = Submission.builder()
                .id(11L).problem(problem).studentName("Bob").language("JAVA")
                .sourceCode(code).verdict("ACCEPTED").createdAt(LocalDateTime.now())
                .codingDurationMs(180_000L).keystrokeCount(160).pasteCount(0).pastedChars(0)
                .largestPasteChars(0).tabBlurCount(0).integrityScore(0).integrityLevel("LOW")
                .integritySignals("").build();

        when(problemRepository.findById(1L)).thenReturn(java.util.Optional.of(problem));
        when(submissionRepository.findByProblemIdWithUserOrderByCreatedAtDesc(1L)).thenReturn(List.of(subB, subA));

        List<PlagiarismPairResponse> pairs = plagiarismService.analyzeProblem(1L);

        assertEquals(1, pairs.size());
        PlagiarismPairResponse pair = pairs.getFirst();
        assertNotNull(pair.telemetryA());
        assertNotNull(pair.telemetryB());
        assertEquals("HIGH", pair.telemetryA().integrityLevel());
        assertEquals("LOW", pair.telemetryB().integrityLevel());
        assertEquals(93.0, pair.combinedRiskScore());
    }

    @Test
    void detectClusters_groupsConnectedStudentsAboveThreshold() {
        String sharedCode = """
                public class Main {
                    public static void main(String[] args) {
                        int sum = 0;
                        for (int i = 0; i < 20; i++) {
                            sum += i * 2;
                        }
                        System.out.println(sum);
                    }
                }
                """;
        String distinctCode = """
                public class Main {
                    public static void main(String[] args) {
                        String s = "unique";
                        System.out.println(s.length() + 99);
                    }
                }
                """;
        Problem problem = Problem.builder().id(1L).build();
        Submission a = Submission.builder().id(1L).problem(problem).studentName("Alice").language("JAVA")
                .sourceCode(sharedCode).verdict("ACCEPTED").createdAt(LocalDateTime.now().minusMinutes(10)).build();
        Submission b = Submission.builder().id(2L).problem(problem).studentName("Bob").language("JAVA")
                .sourceCode(sharedCode).verdict("ACCEPTED").createdAt(LocalDateTime.now().minusMinutes(5)).build();
        Submission c = Submission.builder().id(3L).problem(problem).studentName("Charlie").language("JAVA")
                .sourceCode(sharedCode).verdict("ACCEPTED").createdAt(LocalDateTime.now().minusMinutes(2)).build();
        Submission d = Submission.builder().id(4L).problem(problem).studentName("Diana").language("JAVA")
                .sourceCode(distinctCode).verdict("ACCEPTED").createdAt(LocalDateTime.now()).build();

        when(problemRepository.findById(1L)).thenReturn(java.util.Optional.of(problem));
        when(submissionRepository.findByProblemIdWithUserOrderByCreatedAtDesc(1L)).thenReturn(List.of(d, c, b, a));

        List<CollusionClusterResponse> clusters = plagiarismService.detectClusters(1L, 75.0, false);
        assertEquals(1, clusters.size());
        assertEquals(3, clusters.getFirst().memberCount());
        assertEquals(3, clusters.getFirst().edges().size());
    }

    @Test
    void getPairTimelines_flagsAbruptFailedToAcceptedJump() {
        Problem problem = Problem.builder().id(1L).build();
        Submission a1 = Submission.builder()
                .id(1L).problem(problem).studentName("Alice").language("JAVA")
                .sourceCode("public class Main { public static void main(String[] a) { int x = 1; System.out.println(x); } }")
                .verdict("WRONG_ANSWER").passedCount(0).totalCount(2)
                .createdAt(LocalDateTime.now().minusMinutes(5)).build();
        Submission a2 = Submission.builder()
                .id(2L).problem(problem).studentName("Alice").language("JAVA")
                .sourceCode("""
                        public class Main {
                            public static void main(String[] args) {
                                int[] nums = {1, 2, 3, 4};
                                int target = 0;
                                for (int v : nums) target += v * 3;
                                System.out.println(target);
                            }
                        }
                        """)
                .verdict("ACCEPTED").passedCount(2).totalCount(2)
                .integrityScore(75).integrityLevel("HIGH")
                .createdAt(LocalDateTime.now().minusMinutes(1)).build();
        Submission b1 = Submission.builder()
                .id(3L).problem(problem).studentName("Bob").language("JAVA")
                .sourceCode("public class Main { public static void main(String[] a) { System.out.println(30); } }")
                .verdict("ACCEPTED").passedCount(2).totalCount(2)
                .createdAt(LocalDateTime.now()).build();

        when(problemRepository.findById(1L)).thenReturn(java.util.Optional.of(problem));
        when(submissionRepository.findById(2L)).thenReturn(java.util.Optional.of(a2));
        when(submissionRepository.findById(3L)).thenReturn(java.util.Optional.of(b1));
        when(submissionRepository.findByProblemIdWithUserOrderByCreatedAtDesc(1L)).thenReturn(List.of(b1, a2, a1));

        SubmissionTimelineResponse timelines = plagiarismService.getPairTimelines(1L, 2L, 3L);
        assertEquals(2, timelines.attemptsA().size());
        assertTrue(timelines.attemptsA().get(1).abruptJump());
        assertNotNull(timelines.attemptsA().get(1).jumpReason());
    }
}
