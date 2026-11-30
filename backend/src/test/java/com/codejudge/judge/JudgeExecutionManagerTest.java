package com.codejudge.judge;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class JudgeExecutionManagerTest {

    @Test
    void submitJob_tenQueuedJobs_respectsConcurrencyLimitOfFour() {
        AtomicInteger activeCount = new AtomicInteger(0);
        AtomicInteger maxObservedConcurrency = new AtomicInteger(0);

        JudgeService stubJudge = new JudgeService() {
            @Override
            public JudgeResult evaluate(String language, String sourceCode, List<TestCaseInput> testCases) {
                int current = activeCount.incrementAndGet();
                maxObservedConcurrency.accumulateAndGet(current, Math::max);
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    activeCount.decrementAndGet();
                }
                return new JudgeResult("ACCEPTED", 100L, "", List.of());
            }

            @Override
            public CompletableFuture<JudgeResult> evaluateAsync(
                    String language, String sourceCode, List<TestCaseInput> testCases) {
                return CompletableFuture.completedFuture(evaluate(language, sourceCode, testCases));
            }
        };

        JudgeExecutionManager manager = new JudgeExecutionManager(stubJudge);
        try {
            List<CompletableFuture<JudgeResult>> futures = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                futures.add(manager.submitJob("JAVA", "class Main {}", List.of(new TestCaseInput("", ""))));
            }

            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();

            assertEquals(10, futures.size());
            assertTrue(futures.stream().allMatch(f -> "ACCEPTED".equals(f.join().verdict())));
            assertTrue(maxObservedConcurrency.get() <= 4,
                    "Expected max concurrency <= 4, but observed " + maxObservedConcurrency.get());
            assertTrue(maxObservedConcurrency.get() >= 2,
                    "Expected concurrent execution > 1, but observed " + maxObservedConcurrency.get());
        } finally {
            manager.shutdown();
        }
    }

    @Test
    void submitJob_tenQueuedSandboxJobs_allCompleteCleanly() {
        JudgeExecutionManager manager = new JudgeExecutionManager(new SandboxJudgeService());
        String code = """
                import java.util.Scanner;
                public class Main {
                    public static void main(String[] args) {
                        Scanner sc = new Scanner(System.in);
                        System.out.println(sc.nextInt() * 2);
                    }
                }
                """;

        try {
            List<CompletableFuture<JudgeResult>> futures = new ArrayList<>();
            for (int i = 1; i <= 10; i++) {
                futures.add(manager.submitJob(
                        "JAVA",
                        code,
                        List.of(new TestCaseInput(i + "\n", String.valueOf(i * 2)))
                ));
            }

            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();

            for (CompletableFuture<JudgeResult> future : futures) {
                JudgeResult result = future.join();
                assertEquals("ACCEPTED", result.verdict());
                assertEquals(1, result.testCaseResults().size());
                assertTrue(result.testCaseResults().getFirst().passed());
            }
        } finally {
            manager.shutdown();
        }
    }

    @Test
    void submitJob_tenMixedJobs_updatesJudgeMetricsAccurately() {
        JudgeMetrics metrics = new JudgeMetrics();
        JudgeService mixedJudge = new JudgeService() {
            @Override
            public JudgeResult evaluate(String language, String sourceCode, List<TestCaseInput> testCases) {
                return switch (sourceCode) {
                    case "PASS" -> new JudgeResult("ACCEPTED", 50L, "", List.of());
                    case "TLE" -> new JudgeResult("TIME_LIMIT_EXCEEDED", 2000L, "", List.of());
                    case "SEC" -> new JudgeResult(
                            "RUNTIME_ERROR", 0L, CodeSecurityScanner.SECURITY_VIOLATION_MESSAGE, List.of());
                    case "CE" -> new JudgeResult("COMPILATION_ERROR", 0L, "syntax error", List.of());
                    case "RE" -> new JudgeResult("RUNTIME_ERROR", 20L, "", List.of());
                    default -> new JudgeResult("WRONG_ANSWER", 30L, "", List.of());
                };
            }

            @Override
            public CompletableFuture<JudgeResult> evaluateAsync(
                    String language, String sourceCode, List<TestCaseInput> testCases) {
                return CompletableFuture.completedFuture(evaluate(language, sourceCode, testCases));
            }
        };

        JudgeExecutionManager manager = new JudgeExecutionManager(mixedJudge, metrics);
        try {
            // 4 ACCEPTED, 2 TIME_LIMIT_EXCEEDED, 1 security blocked, 1 WRONG_ANSWER, 1 COMPILATION_ERROR, 1 RUNTIME_ERROR = 10 jobs
            List<String> payloads = List.of(
                    "PASS", "PASS", "PASS", "PASS",
                    "TLE", "TLE",
                    "SEC",
                    "WA",
                    "CE",
                    "RE"
            );

            List<CompletableFuture<JudgeResult>> futures = payloads.stream()
                    .map(code -> manager.submitJob("JAVA", code, List.of(new TestCaseInput("", ""))))
                    .toList();

            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();

            JudgeMetrics.MetricsSnapshot snapshot = metrics.snapshot();
            assertEquals(0, snapshot.activeJobs());
            assertEquals(0, snapshot.queuedJobs());
            assertEquals(10L, snapshot.totalSubmissionsProcessed());
            assertEquals(4L, snapshot.acceptedCount());
            assertEquals(1L, snapshot.wrongAnswerCount());
            assertEquals(1L, snapshot.compileErrorCount());
            assertEquals(1L, snapshot.runtimeErrorCount());
            assertEquals(2L, snapshot.tleCount());
            assertEquals(1L, snapshot.securityBlockedCount());
            // Total execution time: 4*50 + 2*2000 + 1*0 + 1*30 + 1*0 + 1*20 = 4250 -> avg 425.0
            assertEquals(425.0, snapshot.averageExecutionTimeMs(), 0.001);
        } finally {
            manager.shutdown();
        }
    }
}
