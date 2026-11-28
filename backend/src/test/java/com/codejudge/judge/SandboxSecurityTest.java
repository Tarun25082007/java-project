package com.codejudge.judge;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SandboxSecurityTest {

    private final JudgeService judgeService = new SandboxJudgeService();

    @Test
    void evaluate_stdoutBomb_terminatesCleanlyWithOutputLimitExceeded() {
        String code = """
                public class Main {
                    public static void main(String[] args) {
                        while (true) {
                            System.out.println("spam");
                        }
                    }
                }
                """;

        List<TestCaseInput> testCases = List.of(
                new TestCaseInput("", "spam")
        );

        JudgeResult result = judgeService.evaluate("JAVA", code, testCases);

        assertEquals("RUNTIME_ERROR", result.verdict());
        assertEquals(1, result.testCaseResults().size());
        assertFalse(result.testCaseResults().getFirst().passed());
        assertEquals("RUNTIME_ERROR", result.testCaseResults().getFirst().verdict());
        assertEquals("Output limit exceeded", result.testCaseResults().getFirst().actualOutput());
    }

    @Test
    void evaluate_memoryBomb_returnsRuntimeError() {
        String code = """
                public class Main {
                    public static void main(String[] args) {
                        int[] arr = new int[Integer.MAX_VALUE];
                        System.out.println(arr.length);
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
    void evaluate_restrictedJavaApi_blockedBeforeCompilation() {
        String code = """
                public class Main {
                    public static void main(String[] args) throws Exception {
                        Runtime.getRuntime().exec("calc");
                    }
                }
                """;

        List<TestCaseInput> testCases = List.of(
                new TestCaseInput("", "")
        );

        JudgeResult result = judgeService.evaluate("JAVA", code, testCases);

        assertEquals("RUNTIME_ERROR", result.verdict());
        assertEquals("Security violation: restricted API usage detected", result.compileOutput());
        assertTrue(result.testCaseResults().isEmpty());
    }

    @Test
    void evaluate_restrictedCApi_blockedBeforeCompilation() {
        String cCode = """
                #include <stdlib.h>
                int main() {
                    system("calc");
                    return 0;
                }
                """;

        List<TestCaseInput> testCases = List.of(
                new TestCaseInput("", "")
        );

        JudgeResult result = judgeService.evaluate("C", cCode, testCases);

        assertEquals("RUNTIME_ERROR", result.verdict());
        assertEquals("Security violation: restricted API usage detected", result.compileOutput());
        assertTrue(result.testCaseResults().isEmpty());
    }

    @Test
    void evaluate_restrictedPythonApi_blockedBeforeExecution() {
        String pyCode = """
                import os
                os.system("echo pwned")
                """;

        List<TestCaseInput> testCases = List.of(
                new TestCaseInput("", "")
        );

        JudgeResult result = judgeService.evaluate("PYTHON", pyCode, testCases);

        assertEquals("RUNTIME_ERROR", result.verdict());
        assertEquals("Security violation: restricted API usage detected", result.compileOutput());
        assertTrue(result.testCaseResults().isEmpty());
    }
}
