package com.codejudge.judge;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class JudgeConcurrencyBenchmarkTest {

    @Test
    void submitJob_fiftyConcurrentMixedJobs_completesCleanlyWithAccurateMetricsAndNoTempLeaks() throws IOException {
        Path tmpDir = Path.of(System.getProperty("java.io.tmpdir"));
        Set<Path> judgeDirsBefore = listJudgeTempDirs(tmpDir);

        JudgeMetrics metrics = new JudgeMetrics();
        JudgeExecutionManager manager = new JudgeExecutionManager(new SandboxJudgeService(), metrics);

        try {
            List<CompletableFuture<JudgeResult>> futures = new ArrayList<>(50);

            enqueuePreset(manager, futures, "java_accepted", 20);
            enqueuePreset(manager, futures, "java_wrong_answer", 10);
            enqueuePreset(manager, futures, "java_compile_error", 10);
            enqueuePreset(manager, futures, "java_tle", 5);
            enqueuePreset(manager, futures, "java_security_block", 5);

            assertEquals(50, futures.size());

            long startMs = System.currentTimeMillis();
            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
            long elapsedMs = System.currentTimeMillis() - startMs;

            List<JudgeResult> results = futures.stream().map(CompletableFuture::join).toList();

            long accepted = results.stream().filter(r -> "ACCEPTED".equals(r.verdict())).count();
            long wrongAnswer = results.stream().filter(r -> "WRONG_ANSWER".equals(r.verdict())).count();
            long compileError = results.stream().filter(r -> "COMPILATION_ERROR".equals(r.verdict())).count();
            long tle = results.stream().filter(r -> "TIME_LIMIT_EXCEEDED".equals(r.verdict())).count();
            long securityBlocked = results.stream()
                    .filter(r -> "RUNTIME_ERROR".equals(r.verdict())
                            && CodeSecurityScanner.SECURITY_VIOLATION_MESSAGE.equals(r.compileOutput()))
                    .count();

            assertEquals(20L, accepted);
            assertEquals(10L, wrongAnswer);
            assertEquals(10L, compileError);
            assertEquals(5L, tle);
            assertEquals(5L, securityBlocked);

            JudgeMetrics.MetricsSnapshot snapshot = metrics.snapshot();
            assertEquals(0, snapshot.activeJobs());
            assertEquals(0, snapshot.queuedJobs());
            assertEquals(50L, snapshot.totalSubmissionsProcessed());
            assertEquals(20L, snapshot.acceptedCount());
            assertEquals(5L, snapshot.tleCount());
            assertEquals(5L, snapshot.securityBlockedCount());

            Set<Path> judgeDirsAfter = listJudgeTempDirs(tmpDir);
            judgeDirsAfter.removeAll(judgeDirsBefore);
            assertTrue(judgeDirsAfter.isEmpty(),
                    "Expected no leaked judge_* temp directories, found: " + judgeDirsAfter);

            assertTrue(elapsedMs < 60_000,
                    "Expected 50-job benchmark to finish within 60s, took " + elapsedMs + " ms");
        } finally {
            manager.shutdown();
        }
    }

    private static void enqueuePreset(
            JudgeExecutionManager manager,
            List<CompletableFuture<JudgeResult>> futures,
            String presetName,
            int count) {
        DemoPresets.DemoPreset preset = DemoPresets.find(presetName)
                .orElseThrow(() -> new IllegalArgumentException("Missing preset: " + presetName));
        for (int i = 0; i < count; i++) {
            futures.add(manager.submitJob(preset.language(), preset.sourceCode(), preset.toTestCases()));
        }
    }

    private static Set<Path> listJudgeTempDirs(Path tmpDir) throws IOException {
        try (Stream<Path> stream = Files.list(tmpDir)) {
            return stream
                    .filter(Files::isDirectory)
                    .filter(p -> p.getFileName().toString().startsWith("judge_"))
                    .collect(Collectors.toSet());
        }
    }
}
