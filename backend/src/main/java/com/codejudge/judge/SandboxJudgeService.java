package com.codejudge.judge;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

@Service
public class SandboxJudgeService implements JudgeService {

    private static final Executor VIRTUAL_THREAD_RUNNER = runnable -> Thread.ofVirtual().start(runnable);

    private final JudgeProperties properties;
    private final SandboxExecutor sandboxExecutor;

    public SandboxJudgeService() {
        this(new JudgeProperties());
    }

    @Autowired
    public SandboxJudgeService(JudgeProperties properties) {
        this(properties, "docker".equalsIgnoreCase(properties.getSandboxMode())
                ? new DockerSandboxExecutor(properties.getDockerImage())
                : new LocalProcessExecutor());
    }

    public SandboxJudgeService(JudgeProperties properties, SandboxExecutor sandboxExecutor) {
        this.properties = properties;
        this.sandboxExecutor = sandboxExecutor;
    }

    @Override
    public CompletableFuture<JudgeResult> evaluateAsync(
            String language, String sourceCode, List<TestCaseInput> testCases) {
        return CompletableFuture.supplyAsync(() -> evaluate(language, sourceCode, testCases), VIRTUAL_THREAD_RUNNER);
    }

    @Override
    public JudgeResult evaluate(String language, String sourceCode, List<TestCaseInput> testCases) {
        return evaluate(language, sourceCode, testCases, null, null);
    }

    @Override
    public JudgeResult evaluate(
            String language,
            String sourceCode,
            List<TestCaseInput> testCases,
            Integer timeLimitMs,
            Integer memoryLimitMb) {
        return evaluate(language, sourceCode, testCases, timeLimitMs, memoryLimitMb, null);
    }

    @Override
    public JudgeResult evaluate(
            String language,
            String sourceCode,
            List<TestCaseInput> testCases,
            Integer timeLimitMs,
            Integer memoryLimitMb,
            String harnessCode) {
        if (sourceCode == null) {
            throw new IllegalArgumentException("Source code must not be null");
        }
        long defaultRunMs = Math.max(100L, properties.getRunTimeoutSeconds() * 1000L);
        long maxRunMs = Math.max(defaultRunMs, properties.getMaxRunTimeoutSeconds() * 1000L);
        long effectiveRunTimeoutMs = timeLimitMs == null
                ? defaultRunMs
                : Math.max(100L, Math.min(timeLimitMs, maxRunMs));
        int defaultMemMb = Math.max(32, properties.getJavaMaxMemoryMb());
        int maxMemMb = Math.max(defaultMemMb, properties.getMaxMemoryMb());
        int effectiveJavaMemoryMb = memoryLimitMb == null
                ? defaultMemMb
                : Math.max(32, Math.min(memoryLimitMb, maxMemMb));

        LanguageRunner runner = resolveRunner(language, effectiveJavaMemoryMb);

        if (sourceCode.getBytes(StandardCharsets.UTF_8).length > properties.getMaxSourceCodeBytes()) {
            return new JudgeResult(
                    "COMPILATION_ERROR",
                    0L,
                    "Source code exceeds maximum allowed size of " + properties.getMaxSourceCodeBytes() + " bytes",
                    List.of());
        }

        Optional<String> securityError = CodeSecurityScanner.scan(runner.languageId(), sourceCode);
        if (securityError.isPresent()) {
            return new JudgeResult("RUNTIME_ERROR", 0L, securityError.get(), List.of());
        }
        if (harnessCode != null && !harnessCode.isBlank()) {
            Optional<String> harnessSecurityError = CodeSecurityScanner.scan(runner.languageId(), harnessCode);
            if (harnessSecurityError.isPresent()) {
                return new JudgeResult("RUNTIME_ERROR", 0L, harnessSecurityError.get(), List.of());
            }
        }

        List<TestCaseInput> cases = testCases == null ? List.of() : testCases;
        if (cases.isEmpty()) {
            return new JudgeResult("RUNTIME_ERROR", 0L, "No test cases configured for problem.", List.of());
        }

        boolean hasHarness = harnessCode != null && !harnessCode.isBlank();
        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("judge_");
            runner.writeSource(tempDir, sourceCode, harnessCode);

            Optional<List<String>> compileCmd = runner.compileCommand(hasHarness);
            if (compileCmd.isPresent()) {
                CompileOutcome compileOutcome = compile(
                        tempDir, compileCmd.get(), runner.compilerMissingMessage(), effectiveJavaMemoryMb);
                if (!compileOutcome.success()) {
                    return new JudgeResult("COMPILATION_ERROR", 0L, compileOutcome.output(), List.of());
                }
            }

            List<TestCaseOutcome> outcomes = new ArrayList<>(cases.size());
            long totalTimeMs = 0L;
            String overallVerdict = "ACCEPTED";
            long wallDeadlineNanos = System.nanoTime()
                    + TimeUnit.SECONDS.toNanos(Math.max(1, properties.getMaxSubmissionWallSeconds()));

            for (int i = 0; i < cases.size(); i++) {
                long remainingWallMs = TimeUnit.NANOSECONDS.toMillis(wallDeadlineNanos - System.nanoTime());
                if (remainingWallMs <= 0) {
                    String expected = cases.get(i).expectedOutput() == null
                            ? ""
                            : OutputComparator.truncatePreview(cases.get(i).expectedOutput());
                    outcomes.add(new TestCaseOutcome(
                            i + 1, false, "TIME_LIMIT_EXCEEDED", 0L,
                            "Submission wall-clock limit exceeded", expected));
                    if ("ACCEPTED".equals(overallVerdict)) {
                        overallVerdict = "TIME_LIMIT_EXCEEDED";
                    }
                    break;
                }
                long caseTimeoutMs = Math.min(effectiveRunTimeoutMs, Math.max(100L, remainingWallMs));
                TestCaseOutcome outcome = runSingleTestCase(
                        tempDir, runner, i + 1, cases.get(i), caseTimeoutMs, effectiveJavaMemoryMb);
                outcomes.add(outcome);
                totalTimeMs += outcome.executionTimeMs();
                if (!outcome.passed() && "ACCEPTED".equals(overallVerdict)) {
                    overallVerdict = outcome.verdict();
                }
                if (properties.isFailFastOnTle() && "TIME_LIMIT_EXCEEDED".equals(outcome.verdict())) {
                    break;
                }
            }

            return new JudgeResult(overallVerdict, totalTimeMs, "", outcomes);
        } catch (IOException e) {
            throw new IllegalStateException("Sandbox execution failed due to I/O error", e);
        } finally {
            deleteRecursively(tempDir);
        }
    }

    private LanguageRunner resolveRunner(String language, int effectiveJavaMemoryMb) {
        if (language == null) {
            throw new IllegalArgumentException("Unsupported language: null");
        }
        boolean isWindows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
        boolean linuxTarget = "docker".equalsIgnoreCase(properties.getSandboxMode()) || !isWindows;
        return switch (language.trim().toUpperCase(Locale.ROOT)) {
            case "JAVA" -> new JavaRunner(effectiveJavaMemoryMb);
            case "C" -> new CRunner(linuxTarget);
            case "PYTHON" -> new PythonRunner(linuxTarget);
            default -> throw new IllegalArgumentException("Unsupported language: " + language);
        };
    }

    private CompileOutcome compile(
            Path tempDir, List<String> compileCommand, String compilerMissingMessage, int memoryLimitMb) {
        String executionId = UUID.randomUUID().toString();
        ProcessBuilder pb = sandboxExecutor.buildProcess(
                tempDir, compileCommand, Math.max(256, memoryLimitMb), executionId, false);
        boolean exitedCleanly = false;
        try {
            long compileTimeoutMs = Math.max(1000L, properties.getCompileTimeoutSeconds() * 1000L);
            ProcessResult result = executeProcess(pb, null, compileTimeoutMs);
            if (result.outputLimitExceeded()) {
                return new CompileOutcome(false, "Compilation output limit exceeded.");
            }
            if (result.timedOut()) {
                return new CompileOutcome(false,
                        "Compilation timed out after " + properties.getCompileTimeoutSeconds() + " seconds.");
            }
            exitedCleanly = true;
            if (result.exitCode() != 0) {
                String errorOutput = OutputComparator.truncate(
                        result.stderr().isBlank() ? result.stdout() : result.stderr(),
                        OutputComparator.MAX_ERROR_CHARS);
                return new CompileOutcome(false, errorOutput);
            }
            return new CompileOutcome(true, "");
        } catch (IOException e) {
            return new CompileOutcome(false, compilerMissingMessage);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new CompileOutcome(false, "Compilation interrupted.");
        } finally {
            if (!exitedCleanly) {
                sandboxExecutor.cleanup(executionId);
            }
        }
    }

    private TestCaseOutcome runSingleTestCase(
            Path tempDir, LanguageRunner runner, int index, TestCaseInput testCase, long timeoutMs, int memoryLimitMb) {
        String input = testCase.input() == null ? "" : testCase.input();
        String expected = testCase.expectedOutput() == null ? "" : testCase.expectedOutput();

        String executionId = UUID.randomUUID().toString();
        ProcessBuilder pb = sandboxExecutor.buildProcess(
                tempDir, runner.buildRunProcess(tempDir).command(), memoryLimitMb, executionId, true);
        boolean exitedCleanly = false;
        try {
            ProcessResult result = executeProcess(pb, input, timeoutMs);

            if (result.outputLimitExceeded()) {
                return new TestCaseOutcome(index, false, "RUNTIME_ERROR", result.elapsedMs(),
                        "Output limit exceeded", expected);
            }
            if (result.timedOut()) {
                return new TestCaseOutcome(index, false, "TIME_LIMIT_EXCEEDED", result.elapsedMs(), "", expected);
            }
            exitedCleanly = true;
            if (result.exitCode() != 0) {
                String errorOutput = OutputComparator.truncate(
                        combineFailureOutput(result.stdout(), result.stderr()),
                        OutputComparator.MAX_ERROR_CHARS);
                return new TestCaseOutcome(index, false, "RUNTIME_ERROR", result.elapsedMs(), errorOutput, expected);
            }

            String normalizedActual = OutputComparator.normalize(result.stdout());
            boolean hasExpectedOutput = testCase.expectedOutput() != null;
            if (!hasExpectedOutput) {
                return new TestCaseOutcome(
                        index,
                        true,
                        "ACCEPTED",
                        result.elapsedMs(),
                        OutputComparator.truncatePreview(normalizedActual),
                        "");
            }

            String normalizedExpected = OutputComparator.normalize(expected);
            boolean passed = normalizedActual.equals(normalizedExpected);
            String verdict = passed ? "ACCEPTED" : "WRONG_ANSWER";

            String actualPreview = OutputComparator.truncatePreview(normalizedActual);
            String expectedPreview = OutputComparator.truncatePreview(normalizedExpected);

            return new TestCaseOutcome(index, passed, verdict, result.elapsedMs(), actualPreview, expectedPreview);
        } catch (IOException e) {
            return new TestCaseOutcome(index, false, "COMPILATION_ERROR", 0L, runner.compilerMissingMessage(), expected);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new TestCaseOutcome(index, false, "RUNTIME_ERROR", 0L, "Execution interrupted.", expected);
        } finally {
            if (!exitedCleanly) {
                sandboxExecutor.cleanup(executionId);
            }
        }
    }

    private ProcessResult executeProcess(ProcessBuilder pb, String stdinInput, long timeoutMs)
            throws IOException, InterruptedException {
        long startNanos = System.nanoTime();
        Process process = pb.start();
        AtomicBoolean outputLimitExceeded = new AtomicBoolean(false);
        AtomicInteger totalOutputBytes = new AtomicInteger(0);
        int maxOutputBytes = properties.getMaxOutputBytes();

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<String> stdoutFuture = executor.submit(
                    () -> readBoundedStream(
                            process.getInputStream(), process, outputLimitExceeded, totalOutputBytes, maxOutputBytes));
            Future<String> stderrFuture = executor.submit(
                    () -> readBoundedStream(
                            process.getErrorStream(), process, outputLimitExceeded, totalOutputBytes, maxOutputBytes));

            if (stdinInput != null) {
                executor.submit(() -> {
                    try (OutputStream stdin = process.getOutputStream()) {
                        stdin.write(stdinInput.getBytes(StandardCharsets.UTF_8));
                        stdin.flush();
                    } catch (IOException ignored) {
                        // Process may exit or be killed before consuming all stdin.
                    }
                });
            } else {
                try {
                    process.getOutputStream().close();
                } catch (IOException ignored) {
                }
            }

            boolean finished;
            try {
                finished = process.waitFor(timeoutMs, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                terminateProcessAndReaders(process, stdoutFuture, stderrFuture, executor);
                throw e;
            }

            long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
            if (outputLimitExceeded.get()) {
                terminateProcessAndReaders(process, stdoutFuture, stderrFuture, executor);
                return new ProcessResult(-1, elapsedMs, true, false, "", "");
            }
            if (!finished) {
                terminateProcessAndReaders(process, stdoutFuture, stderrFuture, executor);
                return new ProcessResult(-1, elapsedMs, false, true, "", "");
            }

            String stdout = getFutureSafely(stdoutFuture);
            String stderr = getFutureSafely(stderrFuture);
            if (outputLimitExceeded.get()) {
                return new ProcessResult(-1, elapsedMs, true, false, "", "");
            }
            return new ProcessResult(process.exitValue(), elapsedMs, false, false, stdout, stderr);
        }
    }

    private static void terminateProcessAndReaders(
            Process process,
            Future<String> stdoutFuture,
            Future<String> stderrFuture,
            ExecutorService executor) {
        killProcessTree(process);
        closeProcessStreams(process);
        stdoutFuture.cancel(true);
        stderrFuture.cancel(true);
        executor.shutdownNow();
    }

    private static void closeProcessStreams(Process process) {
        try {
            process.getOutputStream().close();
        } catch (IOException ignored) {
        }
        try {
            process.getInputStream().close();
        } catch (IOException ignored) {
        }
        try {
            process.getErrorStream().close();
        } catch (IOException ignored) {
        }
    }

    private static String combineFailureOutput(String stdout, String stderr) {
        if (stderr != null && !stderr.isBlank()) {
            return (stdout == null || stdout.isBlank()) ? stderr : stdout + "\n" + stderr;
        }
        return stdout == null ? "" : stdout;
    }

    private static void killProcessTree(Process process) {
        process.descendants().forEach(ProcessHandle::destroyForcibly);
        process.destroyForcibly();
    }

    private static String readBoundedStream(
            InputStream inputStream,
            Process process,
            AtomicBoolean outputLimitExceeded,
            AtomicInteger totalOutputBytes,
            int maxOutputBytes)
            throws IOException {
        byte[] buffer = new byte[4096];
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int read;
        while ((read = inputStream.read(buffer)) != -1) {
            int prevTotal = totalOutputBytes.getAndAdd(read);
            if (prevTotal + read > maxOutputBytes) {
                int remaining = maxOutputBytes - prevTotal;
                if (remaining > 0) {
                    out.write(buffer, 0, remaining);
                }
                outputLimitExceeded.set(true);
                killProcessTree(process);
                break;
            }
            out.write(buffer, 0, read);
        }
        return out.toString(StandardCharsets.UTF_8);
    }

    private static String getFutureSafely(Future<String> future) {
        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "";
        } catch (ExecutionException e) {
            return "";
        }
    }

    private static void deleteRecursively(Path dir) {
        if (dir == null || !Files.exists(dir)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (Exception ignored) {
                            // Windows may briefly hold locks on terminated executables; ignore cleanly.
                        }
                    });
        } catch (Exception ignored) {
        }
    }

    private record CompileOutcome(boolean success, String output) {
    }

    private record ProcessResult(
            int exitCode,
            long elapsedMs,
            boolean outputLimitExceeded,
            boolean timedOut,
            String stdout,
            String stderr
    ) {
    }
}
