package com.codejudge.judge;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class SandboxJudgeServiceTest {

    private final JudgeService judgeService = new SandboxJudgeService();

    @Test
    void evaluate_passingJavaSolution_returnsAccepted() {
        String code = """
                import java.util.Scanner;
                public class Main {
                    public static void main(String[] args) {
                        Scanner sc = new Scanner(System.in);
                        int a = sc.nextInt();
                        int b = sc.nextInt();
                        System.out.println(a + b);
                    }
                }
                """;

        List<TestCaseInput> testCases = List.of(
                new TestCaseInput("2 3\n", "5"),
                new TestCaseInput("10 25\n", "35")
        );

        JudgeResult result = judgeService.evaluate("JAVA", code, testCases);

        assertEquals("ACCEPTED", result.verdict());
        assertEquals("", result.compileOutput());
        assertEquals(2, result.testCaseResults().size());
        assertTrue(result.testCaseResults().stream().allMatch(TestCaseOutcome::passed));
    }

    @Test
    void evaluate_incorrectOutput_returnsWrongAnswer() {
        String code = """
                public class Main {
                    public static void main(String[] args) {
                        System.out.println("42");
                    }
                }
                """;

        List<TestCaseInput> testCases = List.of(
                new TestCaseInput("", "100")
        );

        JudgeResult result = judgeService.evaluate("JAVA", code, testCases);

        assertEquals("WRONG_ANSWER", result.verdict());
        assertEquals(1, result.testCaseResults().size());
        assertFalse(result.testCaseResults().getFirst().passed());
        assertEquals("WRONG_ANSWER", result.testCaseResults().getFirst().verdict());
        assertEquals("42", result.testCaseResults().getFirst().actualOutput());
    }

    @Test
    void evaluate_syntaxError_returnsCompilationError() {
        String code = """
                public class Main {
                    public static void main(String[] args) {
                        System.out.println("missing semicolon")
                    }
                }
                """;

        List<TestCaseInput> testCases = List.of(
                new TestCaseInput("", "missing semicolon")
        );

        JudgeResult result = judgeService.evaluate("JAVA", code, testCases);

        assertEquals("COMPILATION_ERROR", result.verdict());
        assertFalse(result.compileOutput().isBlank());
        assertTrue(result.testCaseResults().isEmpty());
    }

    @Test
    void evaluate_infiniteLoop_returnsTimeLimitExceeded() {
        String code = """
                public class Main {
                    public static void main(String[] args) {
                        while (true) {
                        }
                    }
                }
                """;

        List<TestCaseInput> testCases = List.of(
                new TestCaseInput("", "")
        );

        long startMs = System.currentTimeMillis();
        JudgeResult result = judgeService.evaluate("JAVA", code, testCases);
        long elapsedMs = System.currentTimeMillis() - startMs;

        assertEquals("TIME_LIMIT_EXCEEDED", result.verdict());
        assertEquals(1, result.testCaseResults().size());
        assertFalse(result.testCaseResults().getFirst().passed());
        assertEquals("TIME_LIMIT_EXCEEDED", result.testCaseResults().getFirst().verdict());
        assertTrue(elapsedMs >= 1800 && elapsedMs < 6000,
                "Expected ~2s timeout, but took " + elapsedMs + " ms");
    }

    @Test
    void evaluate_divisionByZero_returnsRuntimeError() {
        String code = """
                public class Main {
                    public static void main(String[] args) {
                        int x = 10 / 0;
                        System.out.println(x);
                    }
                }
                """;

        List<TestCaseInput> testCases = List.of(
                new TestCaseInput("", "0")
        );

        JudgeResult result = judgeService.evaluate("JAVA", code, testCases);

        assertEquals("RUNTIME_ERROR", result.verdict());
        assertEquals(1, result.testCaseResults().size());
        assertFalse(result.testCaseResults().getFirst().passed());
        assertEquals("RUNTIME_ERROR", result.testCaseResults().getFirst().verdict());
    }

    @Test
    void evaluateAsync_fiveConcurrentSubmissionsWithInfiniteLoops_finishUnderFourSeconds() {
        String passingCode = """
                import java.util.Scanner;
                public class Main {
                    public static void main(String[] args) {
                        Scanner sc = new Scanner(System.in);
                        System.out.println(sc.nextInt() + sc.nextInt());
                    }
                }
                """;

        String infiniteLoopCode = """
                public class Main {
                    public static void main(String[] args) {
                        while (true) {
                        }
                    }
                }
                """;

        List<TestCaseInput> passingCases = List.of(new TestCaseInput("4 6\n", "10"));
        List<TestCaseInput> loopCases = List.of(new TestCaseInput("", ""));

        String loopLang = isPythonAvailable() ? "PYTHON" : "JAVA";
        String loopCode = isPythonAvailable() ? "while True:\n    pass\n" : infiniteLoopCode;

        long startMs = System.currentTimeMillis();

        List<CompletableFuture<JudgeResult>> futures = List.of(
                judgeService.evaluateAsync("JAVA", passingCode, passingCases),
                judgeService.evaluateAsync(loopLang, loopCode, loopCases),
                judgeService.evaluateAsync("JAVA", passingCode, passingCases),
                judgeService.evaluateAsync(loopLang, loopCode, loopCases),
                judgeService.evaluateAsync("JAVA", passingCode, passingCases)
        );

        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
        long totalElapsedMs = System.currentTimeMillis() - startMs;

        assertTrue(totalElapsedMs < 4000,
                "Expected 5 concurrent evaluations (including 2 infinite loops) to finish under 4s, took " + totalElapsedMs + " ms");

        assertEquals("ACCEPTED", futures.get(0).join().verdict());
        assertEquals("TIME_LIMIT_EXCEEDED", futures.get(1).join().verdict());
        assertEquals("ACCEPTED", futures.get(2).join().verdict());
        assertEquals("TIME_LIMIT_EXCEEDED", futures.get(3).join().verdict());
        assertEquals("ACCEPTED", futures.get(4).join().verdict());
    }

    @Test
    void evaluate_passingCProgram_returnsAccepted() {
        Assumptions.assumeTrue(isGccAvailable(), "GCC not installed; skipping C test");

        String cCode = """
                #include <stdio.h>
                int main() {
                    int a, b;
                    if (scanf("%d %d", &a, &b) == 2) {
                        printf("%d\\n", a + b);
                    }
                    return 0;
                }
                """;

        List<TestCaseInput> testCases = List.of(
                new TestCaseInput("3 7\n", "10"),
                new TestCaseInput("100 23\n", "123")
        );

        JudgeResult result = judgeService.evaluate("C", cCode, testCases);

        assertEquals("ACCEPTED", result.verdict());
        assertEquals("", result.compileOutput());
        assertEquals(2, result.testCaseResults().size());
        assertTrue(result.testCaseResults().stream().allMatch(TestCaseOutcome::passed));
    }

    @Test
    void evaluate_passingPythonProgram_returnsAccepted() {
        Assumptions.assumeTrue(isPythonAvailable(), "Python not installed; skipping Python pass test");

        String pythonCode = """
                import sys
                data = sys.stdin.read().strip().split()
                print(int(data[0]) + int(data[1]))
                """;

        List<TestCaseInput> testCases = List.of(
                new TestCaseInput("12 30\n", "42"),
                new TestCaseInput("7 8\n", "15")
        );

        JudgeResult result = judgeService.evaluate("PYTHON", pythonCode, testCases);

        assertEquals("ACCEPTED", result.verdict());
        assertEquals("", result.compileOutput());
        assertEquals(2, result.testCaseResults().size());
        assertTrue(result.testCaseResults().stream().allMatch(TestCaseOutcome::passed));
    }

    @Test
    void evaluate_pythonInfiniteLoop_returnsTimeLimitExceeded() {
        Assumptions.assumeTrue(isPythonAvailable(), "Python not installed; skipping Python TLE test");

        String pythonCode = """
                while True:
                    pass
                """;

        List<TestCaseInput> testCases = List.of(
                new TestCaseInput("", "")
        );

        JudgeResult result = judgeService.evaluate("PYTHON", pythonCode, testCases);

        assertEquals("TIME_LIMIT_EXCEEDED", result.verdict());
        assertEquals(1, result.testCaseResults().size());
        assertFalse(result.testCaseResults().getFirst().passed());
        assertEquals("TIME_LIMIT_EXCEEDED", result.testCaseResults().getFirst().verdict());
    }

    private static boolean isGccAvailable() {
        try {
            Process process = new ProcessBuilder("gcc", "--version").start();
            return process.waitFor(2, TimeUnit.SECONDS) && process.exitValue() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isPythonAvailable() {
        String exe = System.getProperty("os.name", "").toLowerCase().contains("win") ? "python" : "python3";
        try {
            Process process = new ProcessBuilder(exe, "--version").start();
            return process.waitFor(2, TimeUnit.SECONDS) && process.exitValue() == 0;
        } catch (Exception e) {
            return false;
        }
    }
}
