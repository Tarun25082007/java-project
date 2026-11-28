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
    private final LongAdder tleCount = new LongAdder();
    private final LongAdder securityBlockedCount = new LongAdder();
    private final LongAdder totalExecutionTimeMs = new LongAdder();

    public void incrementQueued() {
        queuedJobs.incrementAndGet();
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
        } else if ("TIME_LIMIT_EXCEEDED".equals(verdict)) {
            tleCount.increment();
        } else if ("RUNTIME_ERROR".equals(verdict)
                && CodeSecurityScanner.SECURITY_VIOLATION_MESSAGE.equals(result.compileOutput())) {
            securityBlockedCount.increment();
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
            long tleCount,
            long securityBlockedCount,
            double averageExecutionTimeMs
    ) {
    }
}
