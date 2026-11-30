package com.codejudge.judge;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.RejectedExecutionException;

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

    @Test
    void evaluate_javaFileReaderAndWildcardNioAndUnicodeEscape_blockedBeforeCompilation() {
        String fileReaderCode = """
                import java.io.FileReader;
                public class Main {
                    public static void main(String[] args) throws Exception {
                        new FileReader("/etc/passwd");
                    }
                }
                """;
        JudgeResult fileReaderResult = judgeService.evaluate("JAVA", fileReaderCode, List.of(new TestCaseInput("", "")));
        assertEquals("RUNTIME_ERROR", fileReaderResult.verdict());
        assertEquals(CodeSecurityScanner.SECURITY_VIOLATION_MESSAGE, fileReaderResult.compileOutput());

        String wildcardNioCode = """
                import java.nio.file.*;
                public class Main {
                    public static void main(String[] args) throws Exception {
                        Files.readString(Path.of("/etc/passwd"));
                    }
                }
                """;
        JudgeResult wildcardResult = judgeService.evaluate("JAVA", wildcardNioCode, List.of(new TestCaseInput("", "")));
        assertEquals("RUNTIME_ERROR", wildcardResult.verdict());
        assertEquals(CodeSecurityScanner.SECURITY_VIOLATION_MESSAGE, wildcardResult.compileOutput());

        String unicodeEscapedRuntime = "\\" + "u0052untime";
        String unicodeCode = """
                public class Main {
                    public static void main(String[] args) throws Exception {
                        %s.getRuntime().exec("id");
                    }
                }
                """.formatted(unicodeEscapedRuntime);
        JudgeResult unicodeResult = judgeService.evaluate("JAVA", unicodeCode, List.of(new TestCaseInput("", "")));
        assertEquals("RUNTIME_ERROR", unicodeResult.verdict());
        assertEquals(CodeSecurityScanner.SECURITY_VIOLATION_MESSAGE, unicodeResult.compileOutput());
    }

    @Test
    void evaluate_cFopenAndQuotedInclude_blockedBeforeCompilation() {
        String fopenCode = """
                #include <stdio.h>
                int main(void) {
                    FILE *f = fopen("/etc/passwd", "r");
                    return f == NULL;
                }
                """;
        JudgeResult fopenResult = judgeService.evaluate("C", fopenCode, List.of(new TestCaseInput("", "")));
        assertEquals("RUNTIME_ERROR", fopenResult.verdict());
        assertEquals(CodeSecurityScanner.SECURITY_VIOLATION_MESSAGE, fopenResult.compileOutput());

        String quotedIncludeCode = """
                #include "/etc/passwd"
                int main(void) {
                    return 0;
                }
                """;
        JudgeResult includeResult = judgeService.evaluate("C", quotedIncludeCode, List.of(new TestCaseInput("", "")));
        assertEquals("RUNTIME_ERROR", includeResult.verdict());
        assertEquals(CodeSecurityScanner.SECURITY_VIOLATION_MESSAGE, includeResult.compileOutput());
    }

    @Test
    void evaluate_pythonOpenAndGetattr_blockedBeforeExecution() {
        String openCode = """
                with open("/etc/passwd") as f:
                    print(f.read())
                """;
        JudgeResult openResult = judgeService.evaluate("PYTHON", openCode, List.of(new TestCaseInput("", "")));
        assertEquals("RUNTIME_ERROR", openResult.verdict());
        assertEquals(CodeSecurityScanner.SECURITY_VIOLATION_MESSAGE, openResult.compileOutput());

        String getattrCode = """
                x = getattr(__builtins__, "eval")
                print(x("1+1"))
                """;
        JudgeResult getattrResult = judgeService.evaluate("PYTHON", getattrCode, List.of(new TestCaseInput("", "")));
        assertEquals("RUNTIME_ERROR", getattrResult.verdict());
        assertEquals(CodeSecurityScanner.SECURITY_VIOLATION_MESSAGE, getattrResult.compileOutput());
    }

    @Test
    void evaluate_oversizedSourceCode_returnsCompilationError() {
        String oversized = "public class Main { public static void main(String[] args) {} } //"
                + "a".repeat(70_000);
        JudgeResult result = judgeService.evaluate("JAVA", oversized, List.of(new TestCaseInput("", "")));

        assertEquals("COMPILATION_ERROR", result.verdict());
        assertTrue(result.compileOutput().contains("65536"));
        assertTrue(result.testCaseResults().isEmpty());
    }

    @Test
    void evaluate_combinedStdoutAndStderrBomb_exceedsSharedOutputLimit() {
        // Neither stream alone exceeds 262,144 bytes, but combined (~280 KB) exceeds the shared limit.
        String code = """
                public class Main {
                    public static void main(String[] args) {
                        String chunk = "X".repeat(1000);
                        for (int i = 0; i < 140; i++) {
                            System.out.println(chunk);
                            System.err.println(chunk);
                        }
                    }
                }
                """;

        JudgeResult result = judgeService.evaluate("JAVA", code, List.of(new TestCaseInput("", "")));

        assertEquals("RUNTIME_ERROR", result.verdict());
        assertEquals(1, result.testCaseResults().size());
        assertFalse(result.testCaseResults().getFirst().passed());
        assertEquals("RUNTIME_ERROR", result.testCaseResults().getFirst().verdict());
        assertEquals("Output limit exceeded", result.testCaseResults().getFirst().actualOutput());
    }

    @Test
    void evaluate_bypassVectors_blockedBeforeExecution() {
        String virtualThreadJava = """
                public class Main {
                    public static void main(String[] args) {
                        Thread.ofVirtual().start(() -> {});
                    }
                }
                """;
        JudgeResult vtRes = judgeService.evaluate("JAVA", virtualThreadJava, List.of(new TestCaseInput("", "")));
        assertEquals("RUNTIME_ERROR", vtRes.verdict());
        assertEquals(CodeSecurityScanner.SECURITY_VIOLATION_MESSAGE, vtRes.compileOutput());

        String angleIncludeC = """
                #include </etc/passwd>
                int main() { return 0; }
                """;
        JudgeResult cRes = judgeService.evaluate("C", angleIncludeC, List.of(new TestCaseInput("", "")));
        assertEquals("RUNTIME_ERROR", cRes.verdict());
        assertEquals(CodeSecurityScanner.SECURITY_VIOLATION_MESSAGE, cRes.compileOutput());

        String fromOsPython = """
                from os import system
                system("echo hi")
                """;
        JudgeResult pyRes = judgeService.evaluate("PYTHON", fromOsPython, List.of(new TestCaseInput("", "")));
        assertEquals("RUNTIME_ERROR", pyRes.verdict());
        assertEquals(CodeSecurityScanner.SECURITY_VIOLATION_MESSAGE, pyRes.compileOutput());
    }

    @Test
    void submitJob_exceedingQueueCap_throwsRejectedExecutionException() {
        JudgeMetrics metrics = new JudgeMetrics();
        metrics.incrementQueued();
        JudgeProperties props = new JudgeProperties() {
            @Override
            public int getMaxQueuedJobs() {
                return 1;
            }
        };
        JudgeExecutionManager manager = new JudgeExecutionManager(judgeService, metrics, props);

        assertThrows(RejectedExecutionException.class, () ->
                manager.submitJob("JAVA", "public class Main {}", List.of(new TestCaseInput("", ""))));
    }
}
