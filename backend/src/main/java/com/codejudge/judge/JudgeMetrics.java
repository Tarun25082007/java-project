package com.codejudge.judge;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

@Component
public class JudgeMetrics {

    private final AtomicInteger activeJobs = new AtomicInteger(0);
    private final AtomicInteger queuedJobs = new AtomicInteger(0);
    private final LongAdder totalSubmissionsProcessed = new LongAdder();
    private final LongAdder acceptedCount = new LongAdder();
    private final LongAdder wrongAnswerCount = new LongAdder();
    private final LongAdder compileErrorCount = new LongAdder();
    private final LongAdder runtimeErrorCount = new LongAdder();
    private final LongAdder tleCount = new LongAdder();
    private final LongAdder securityBlockedCount = new LongAdder();
    private final LongAdder totalExecutionTimeMs = new LongAdder();

    public void incrementQueued() {
        queuedJobs.incrementAndGet();
    }

    public boolean tryIncrementQueued(int maxQueued) {
        while (true) {
            int current = queuedJobs.get();
            if (current >= maxQueued) {
                return false;
            }
            if (queuedJobs.compareAndSet(current, current + 1)) {
                return true;
            }
        }
    }

    public void decrementQueued() {
        queuedJobs.decrementAndGet();
    }

    public void incrementActive() {
        activeJobs.incrementAndGet();
    }

    public void decrementActive() {
        activeJobs.decrementAndGet();
    }

    public void recordCompletion(JudgeResult result) {
        totalSubmissionsProcessed.increment();
        totalExecutionTimeMs.add(result.executionTimeMs());

        String verdict = result.verdict();
        if ("ACCEPTED".equals(verdict)) {
            acceptedCount.increment();
        } else if ("WRONG_ANSWER".equals(verdict)) {
            wrongAnswerCount.increment();
        } else if ("COMPILATION_ERROR".equals(verdict)) {
            compileErrorCount.increment();
        } else if ("TIME_LIMIT_EXCEEDED".equals(verdict)) {
            tleCount.increment();
        } else if ("RUNTIME_ERROR".equals(verdict)) {
            if (CodeSecurityScanner.SECURITY_VIOLATION_MESSAGE.equals(result.compileOutput())) {
                securityBlockedCount.increment();
            } else {
                runtimeErrorCount.increment();
            }
        }
    }

    public MetricsSnapshot snapshot() {
        long processed = totalSubmissionsProcessed.sum();
        double avgMs = processed == 0 ? 0.0 : (double) totalExecutionTimeMs.sum() / processed;
        return new MetricsSnapshot(
                activeJobs.get(),
                queuedJobs.get(),
                processed,
                acceptedCount.sum(),
                wrongAnswerCount.sum(),
                compileErrorCount.sum(),
                runtimeErrorCount.sum(),
                tleCount.sum(),
                securityBlockedCount.sum(),
                avgMs
        );
    }

    public record MetricsSnapshot(
            int activeJobs,
            int queuedJobs,
            long totalSubmissionsProcessed,
            long acceptedCount,
            long wrongAnswerCount,
            long compileErrorCount,
            long runtimeErrorCount,
            long tleCount,
            long securityBlockedCount,
            double averageExecutionTimeMs
    ) {
    }
}
