package com.codejudge.data.service;

import com.codejudge.common.dto.SubmissionResultResponse;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class SubmissionEventBus {

    private static final Logger log = LoggerFactory.getLogger(SubmissionEventBus.class);
    private static final long SSE_TIMEOUT_MS = 120_000L;

    private final ConcurrentHashMap<Long, CopyOnWriteArrayList<Subscriber>> emitters = new ConcurrentHashMap<>();

    public SseEmitter subscribe(Long submissionId) {
        return subscribe(submissionId, null, false);
    }

    public SseEmitter subscribe(Long submissionId, Long viewerUserId, boolean isInstructor) {
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT_MS);
        Subscriber subscriber = new Subscriber(emitter, viewerUserId, isInstructor);
        CopyOnWriteArrayList<Subscriber> list = emitters.computeIfAbsent(
                submissionId, k -> new CopyOnWriteArrayList<>());
        list.add(subscriber);

        Runnable cleanup = () -> removeSubscriber(submissionId, subscriber);
        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(ex -> cleanup.run());
        return emitter;
    }

    public void publish(SubmissionResultResponse result) {
        publish(result, null, false);
    }

    public void publish(SubmissionResultResponse fullResult, Long ownerUserId) {
        publish(fullResult, ownerUserId, false);
    }

    public void publish(SubmissionResultResponse fullResult, Long ownerUserId, boolean maskVerdictForStudent) {
        if (fullResult == null || fullResult.id() == null) {
            return;
        }
        List<Subscriber> list = emitters.get(fullResult.id());
        if (list == null || list.isEmpty()) {
            return;
        }
        for (Subscriber subscriber : list) {
            SubmissionResultResponse payload = redactIfUnauthorized(
                    fullResult, ownerUserId, subscriber, maskVerdictForStudent);
            try {
                subscriber.emitter().send(SseEmitter.event()
                        .name("VERDICT_UPDATE")
                        .data(payload));
                if (!"PENDING".equals(fullResult.verdict())) {
                    subscriber.emitter().complete();
                    removeSubscriber(fullResult.id(), subscriber);
                }
            } catch (IOException | IllegalStateException ex) {
                log.debug("Removing disconnected SSE emitter for submission {}", fullResult.id());
                removeSubscriber(fullResult.id(), subscriber);
            }
        }
    }

    @PreDestroy
    void shutdown() {
        emitters.values().forEach(list -> list.forEach(subscriber -> {
            try {
                subscriber.emitter().complete();
            } catch (Exception ignored) {
            }
        }));
        emitters.clear();
    }

    private SubmissionResultResponse redactIfUnauthorized(
            SubmissionResultResponse fullResult,
            Long ownerUserId,
            Subscriber subscriber,
            boolean maskVerdictForStudent) {
        boolean authorized = subscriber.isInstructor()
                || (ownerUserId != null && Objects.equals(ownerUserId, subscriber.viewerUserId()));
        boolean showTelemetry = subscriber.isInstructor();
        boolean maskVerdict = !subscriber.isInstructor() && maskVerdictForStudent;
        if (authorized && showTelemetry && !maskVerdict) {
            return fullResult;
        }
        if (authorized && fullResult.telemetry() == null && !maskVerdict) {
            return fullResult;
        }
        String visibleVerdict = maskVerdict && !"PENDING".equalsIgnoreCase(fullResult.verdict())
                ? "SUBMITTED"
                : fullResult.verdict();
        return new SubmissionResultResponse(
                fullResult.id(),
                fullResult.problemId(),
                fullResult.problemTitle(),
                fullResult.studentName(),
                fullResult.language(),
                authorized ? fullResult.sourceCode() : null,
                visibleVerdict,
                maskVerdict ? null : fullResult.executionTimeMs(),
                maskVerdict ? "" : fullResult.compileOutput(),
                maskVerdict ? 0 : fullResult.passedCount(),
                maskVerdict ? 0 : fullResult.totalCount(),
                fullResult.createdAt(),
                maskVerdict ? List.of() : fullResult.testCaseResults(),
                showTelemetry ? fullResult.telemetry() : null
        );
    }

    private void removeSubscriber(Long submissionId, Subscriber subscriber) {
        CopyOnWriteArrayList<Subscriber> list = emitters.get(submissionId);
        if (list != null) {
            list.remove(subscriber);
            if (list.isEmpty()) {
                emitters.remove(submissionId, list);
            }
        }
    }

    private record Subscriber(SseEmitter emitter, Long viewerUserId, boolean isInstructor) {
    }
}
