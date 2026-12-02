package com.codejudge.data.service;

import com.codejudge.common.dto.SubmissionResultResponse;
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
        publish(result, null);
    }

    public void publish(SubmissionResultResponse fullResult, Long ownerUserId) {
        if (fullResult == null || fullResult.id() == null) {
            return;
        }
        List<Subscriber> list = emitters.get(fullResult.id());
        if (list == null || list.isEmpty()) {
            return;
        }
        for (Subscriber subscriber : list) {
            SubmissionResultResponse payload = redactIfUnauthorized(fullResult, ownerUserId, subscriber);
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

    private SubmissionResultResponse redactIfUnauthorized(
            SubmissionResultResponse fullResult,
            Long ownerUserId,
            Subscriber subscriber) {
        boolean authorized = subscriber.isInstructor()
                || (ownerUserId != null && Objects.equals(ownerUserId, subscriber.viewerUserId()));
        if (authorized || fullResult.sourceCode() == null) {
            return fullResult;
        }
        return new SubmissionResultResponse(
                fullResult.id(),
                fullResult.problemId(),
                fullResult.problemTitle(),
                fullResult.studentName(),
                fullResult.language(),
                null,
                fullResult.verdict(),
                fullResult.executionTimeMs(),
                fullResult.compileOutput(),
                fullResult.passedCount(),
                fullResult.totalCount(),
                fullResult.createdAt(),
                fullResult.testCaseResults()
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
