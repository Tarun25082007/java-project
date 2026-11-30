package com.codejudge.judge;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class JudgeQueueAtomicityTest {

    @Test
    void submitJob_concurrentBurstNeverExceedsCapacity() throws InterruptedException {
        JudgeProperties props = new JudgeProperties();
        ReflectionTestUtils.setField(props, "maxConcurrentJobs", 2);
        ReflectionTestUtils.setField(props, "maxQueuedJobs", 3);

        CountDownLatch gate = new CountDownLatch(1);
        JudgeService blockingJudge = new JudgeService() {
            @Override
            public CompletableFuture<JudgeResult> evaluateAsync(String l, String s, List<TestCaseInput> t) {
                return CompletableFuture.completedFuture(evaluate(l, s, t));
            }

            @Override
            public JudgeResult evaluate(String l, String s, List<TestCaseInput> t) {
                return evaluate(l, s, t, null, null);
            }

            @Override
            public JudgeResult evaluate(String l, String s, List<TestCaseInput> t, Integer tl, Integer ml) {
                try {
                    gate.await(2, TimeUnit.SECONDS);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
                return new JudgeResult("ACCEPTED", 10L, "", List.of());
            }
        };

        JudgeExecutionManager manager = new JudgeExecutionManager(blockingJudge, new JudgeMetrics(), props);
        AtomicInteger accepted = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();

        try (ExecutorService callers = Executors.newFixedThreadPool(12)) {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < 12; i++) {
                futures.add(callers.submit(() -> {
                    try {
                        manager.submitJob("JAVA", "class Main {}", List.of(new TestCaseInput("1", "1")));
                        accepted.incrementAndGet();
                    } catch (RejectedExecutionException ex) {
                        rejected.incrementAndGet();
                    }
                }));
            }
            for (Future<?> f : futures) {
                try {
                    f.get(3, TimeUnit.SECONDS);
                } catch (ExecutionException | TimeoutException ignored) {
                }
            }
        } finally {
            gate.countDown();
            manager.shutdown();
        }

        assertEquals(5, accepted.get(), "Max capacity is maxConcurrent(2) + maxQueued(3) = 5");
        assertEquals(7, rejected.get());
    }
}
