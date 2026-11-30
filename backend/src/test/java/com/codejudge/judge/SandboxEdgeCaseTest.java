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

    @Test
    void evaluate_publicFinalClassSolution_returnsAccepted() {
        String code = """
                public final class Solution {
                    public static void main(String[] args) {
                        System.out.println("final class ok");
                    }
                }
                """;

        JudgeResult result = judgeService.evaluate("JAVA", code, List.of(new TestCaseInput("", "final class ok")));

        assertEquals("ACCEPTED", result.verdict());
        assertTrue(result.testCaseResults().getFirst().passed());
    }

    @Test
    void evaluate_largeStdinWithInfiniteLoop_timesOutWithoutStdinDeadlock() {
        String largeStdin = "a".repeat(131_072);
        String code = """
                public class Main {
                    public static void main(String[] args) {
                        while (true) {
                        }
                    }
                }
                """;

        long startNanos = System.nanoTime();
        JudgeResult result = judgeService.evaluate("JAVA", code, List.of(new TestCaseInput(largeStdin, "")));
        long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L;

        assertEquals("TIME_LIMIT_EXCEEDED", result.verdict());
        assertFalse(result.testCaseResults().getFirst().passed());
        assertEquals("TIME_LIMIT_EXCEEDED", result.testCaseResults().getFirst().verdict());
        assertTrue(elapsedMs < 10_000L, "Expected timeout without stdin deadlock, but took " + elapsedMs + "ms");
    }

    @Test
    void evaluate_runtimeErrorWithLargeStderr_truncatesOutputTo4000Chars() {
        String code = """
                public class Main {
                    public static void main(String[] args) {
                        for (int i = 0; i < 1000; i++) {
                            System.err.println("Error line " + i + " - " + "x".repeat(20));
                        }
                        System.exit(1);
                    }
                }
                """;

        // System.exit is blocked by security scanner; trigger non-zero exit via uncaught exception after printing
        String runtimeCrashCode = """
                public class Main {
                    public static void main(String[] args) {
                        for (int i = 0; i < 400; i++) {
                            System.err.println("Error line " + i + " - " + "x".repeat(20));
                        }
                        throw new RuntimeException("boom");
                    }
                }
                """;

        JudgeResult result = judgeService.evaluate("JAVA", runtimeCrashCode, List.of(new TestCaseInput("", "")));

        assertEquals("RUNTIME_ERROR", result.verdict());
        String actualOutput = result.testCaseResults().getFirst().actualOutput();
        assertEquals(OutputComparator.MAX_ERROR_CHARS, actualOutput.length());
        assertTrue(actualOutput.endsWith("..."));
    }

    @Test
    void evaluate_javaCharLiteralTextBlockAndNonPublicMain_runsCleanly() {
        String code = """
                public class Main {
                    public static void main(String[] args) {
                        char quote = '"';
                        String block = \"\"\"
                                public class Fake {}
                                \"\"\";
                        System.out.println(quote + "ok");
                    }
                }
                """;

        JudgeResult result = judgeService.evaluate("JAVA", code, List.of(new TestCaseInput("", "\"ok")));
        assertEquals("ACCEPTED", result.verdict());

        String nonPublicSolution = """
                class Solution {
                    public static void main(String[] args) {
                        System.out.println("non-public");
                    }
                }
                """;
        JudgeResult nonPublicRes = judgeService.evaluate(
                "JAVA", nonPublicSolution, List.of(new TestCaseInput("", "non-public")));
        assertEquals("ACCEPTED", nonPublicRes.verdict());
    }

    @Test
    void evaluate_emptyTestCases_returnsRuntimeError() {
        String code = """
                public class Main {
                    public static void main(String[] args) {
                        System.out.println("ok");
                    }
                }
                """;

        JudgeResult result = judgeService.evaluate("JAVA", code, List.of());
        assertEquals("RUNTIME_ERROR", result.verdict());
        assertTrue(result.compileOutput().contains("No test cases"));
    }
}
