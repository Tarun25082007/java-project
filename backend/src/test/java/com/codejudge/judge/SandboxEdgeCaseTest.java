package com.codejudge.judge;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SandboxEdgeCaseTest {

    private final JudgeService judgeService = new SandboxJudgeService();

    @Test
    void evaluate_crlfAndTrailingSpacesAndBlankLines_returnsAccepted() {
        String code = """
                public class Main {
                    public static void main(String[] args) {
                        System.out.print("line1   \\r\\nline2\\t \\r\\n\\r\\n");
                    }
                }
                """;

        List<TestCaseInput> testCases = List.of(
                new TestCaseInput("", "line1\nline2\n")
        );

        JudgeResult result = judgeService.evaluate("JAVA", code, testCases);

        assertEquals("ACCEPTED", result.verdict());
        assertTrue(result.testCaseResults().getFirst().passed());
    }

    @Test
    void evaluate_javaWithPackageStatement_stripsPackageAndReturnsAccepted() {
        String code = """
                package com.student;

                public class Main {
                    public static void main(String[] args) {
                        System.out.println("hello package");
                    }
                }
                """;

        List<TestCaseInput> testCases = List.of(
                new TestCaseInput("", "hello package")
        );

        JudgeResult result = judgeService.evaluate("JAVA", code, testCases);

        assertEquals("ACCEPTED", result.verdict());
        assertEquals("", result.compileOutput());
        assertTrue(result.testCaseResults().getFirst().passed());
    }

    @Test
    void evaluate_javaWithCustomPublicClassName_runsCleanly() {
        String code = """
                package com.student.hw1;

                public class Solution {
                    public static void main(String[] args) {
                        System.out.println("custom class ok");
                    }
                }
                """;

        List<TestCaseInput> testCases = List.of(
                new TestCaseInput("", "custom class ok")
        );

        JudgeResult result = judgeService.evaluate("JAVA", code, testCases);

        assertEquals("ACCEPTED", result.verdict());
        assertTrue(result.testCaseResults().getFirst().passed());
    }

    @Test
    void evaluate_nullTestInput_runsCleanly() {
        String code = """
                public class Main {
                    public static void main(String[] args) {
                        System.out.println("ok");
                    }
                }
                """;

        List<TestCaseInput> testCases = List.of(
                new TestCaseInput(null, "ok")
        );

        JudgeResult result = judgeService.evaluate("JAVA", code, testCases);

        assertEquals("ACCEPTED", result.verdict());
        assertTrue(result.testCaseResults().getFirst().passed());
    }

    @Test
    void evaluate_wrongAnswerLongOutput_truncatesPreviewTo200Chars() {
        String code = """
                public class Main {
                    public static void main(String[] args) {
                        System.out.println("A".repeat(300));
                    }
                }
                """;

        String expected = "B".repeat(300);
        JudgeResult result = judgeService.evaluate("JAVA", code, List.of(new TestCaseInput("", expected)));

        assertEquals("WRONG_ANSWER", result.verdict());
        TestCaseOutcome outcome = result.testCaseResults().getFirst();
        assertFalse(outcome.passed());
        assertEquals(200, outcome.actualOutput().length());
        assertTrue(outcome.actualOutput().endsWith("..."));
        assertEquals(200, outcome.expectedOutput().length());
        assertTrue(outcome.expectedOutput().endsWith("..."));
    }
}
