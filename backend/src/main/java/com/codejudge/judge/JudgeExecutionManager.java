package com.codejudge.judge;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

@Service
public class JudgeExecutionManager {

    private static final Logger log = LoggerFactory.getLogger(JudgeExecutionManager.class);

    private final JudgeService judgeService;
    private final JudgeMetrics metrics;
    private final JudgeProperties properties;
    private final ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();
    private final Semaphore concurrencySemaphore;
    private final Semaphore queueCapacitySemaphore;

    public JudgeExecutionManager(JudgeService judgeService) {
        this(judgeService, new JudgeMetrics(), new JudgeProperties());
    }

    public JudgeExecutionManager(JudgeService judgeService, JudgeMetrics metrics) {
        this(judgeService, metrics, new JudgeProperties());
    }

    @Autowired
    public JudgeExecutionManager(
            JudgeService judgeService, JudgeMetrics metrics, JudgeProperties properties) {
        this.judgeService = judgeService;
        this.metrics = metrics;
        this.properties = properties;
        int maxConcurrent = Math.max(1, properties.getMaxConcurrentJobs());
        int maxQueued = Math.max(1, properties.getMaxQueuedJobs());
        this.concurrencySemaphore = new Semaphore(maxConcurrent);
        this.queueCapacitySemaphore = new Semaphore(maxQueued + maxConcurrent);
    }

    @PreDestroy
    void shutdown() {
        executorService.shutdown();
        long waitSeconds = Math.max(5L, properties.getMaxSubmissionWallSeconds());
        try {
            if (!executorService.awaitTermination(waitSeconds, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            executorService.shutdownNow();
        }
    }

    /**
     * Queues a judge evaluation on a Virtual Thread, bounded by the configured concurrency semaphore.
     */
    public CompletableFuture<JudgeResult> submitJob(
            String language, String sourceCode, List<TestCaseInput> testCases) {
        return submitJob(language, sourceCode, testCases, null, null);
    }

    /**
     * Queues a judge evaluation with per-problem limits on a Virtual Thread, bounded by atomic queue and concurrency caps.
     */
    public CompletableFuture<JudgeResult> submitJob(
            String language,
            String sourceCode,
            List<TestCaseInput> testCases,
            Integer timeLimitMs,
            Integer memoryLimitMb) {
        return submitJob(language, sourceCode, testCases, timeLimitMs, memoryLimitMb, null);
    }

    /**
     * Queues a judge evaluation with optional hidden test harness and per-problem limits on a Virtual Thread.
     */
    public CompletableFuture<JudgeResult> submitJob(
            String language,
            String sourceCode,
            List<TestCaseInput> testCases,
            Integer timeLimitMs,
            Integer memoryLimitMb,
            String harnessCode) {
        if (!queueCapacitySemaphore.tryAcquire()) {
            throw new RejectedExecutionException(
                    "Judge queue capacity reached (" + properties.getMaxQueuedJobs() + ")");
        }
        if (!metrics.tryIncrementQueued(properties.getMaxQueuedJobs())) {
            queueCapacitySemaphore.release();
            throw new RejectedExecutionException(
                    "Judge queue capacity reached (" + properties.getMaxQueuedJobs() + ")");
        }

        int testCount = testCases == null ? 0 : testCases.size();

        try {
            return CompletableFuture.supplyAsync(() -> {
                boolean acquired = false;
                try {
                    try {
                        concurrencySemaphore.acquire();
                        acquired = true;
                    } finally {
                        metrics.decrementQueued();
                    }

                    metrics.incrementActive();
                    try {
                        log.info("Starting judge evaluation: language={}, testCases={}", language, testCount);

                        long startNanos = System.nanoTime();
                        JudgeResult result = judgeService.evaluate(
                                language, sourceCode, testCases, timeLimitMs, memoryLimitMb, harnessCode);
                        long wallTimeMs = (System.nanoTime() - startNanos) / 1_000_000L;

                        metrics.recordCompletion(result);
                        log.info("Finished judge evaluation: language={}, verdict={}, executionTimeMs={}, wallTimeMs={}",
                                language, result.verdict(), result.executionTimeMs(), wallTimeMs);
                        return result;
                    } finally {
                        metrics.decrementActive();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn("Judge evaluation interrupted while waiting for semaphore permit: language={}", language);
                    throw new IllegalStateException("Judge evaluation was interrupted", e);
                } finally {
                    if (acquired) {
                        concurrencySemaphore.release();
                    }
                    queueCapacitySemaphore.release();
                }
            }, executorService);
        } catch (RuntimeException | Error ex) {
            metrics.decrementQueued();
            queueCapacitySemaphore.release();
            throw ex;
        }
    }
}
