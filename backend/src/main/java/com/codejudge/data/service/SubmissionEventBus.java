package com.codejudge.data.service;

import com.codejudge.common.dto.SubmissionResultResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class SubmissionEventBus {

    private static final Logger log = LoggerFactory.getLogger(SubmissionEventBus.class);
    private static final long SSE_TIMEOUT_MS = 120_000L;

    private final ConcurrentHashMap<Long, CopyOnWriteArrayList<SseEmitter>> emitters = new ConcurrentHashMap<>();

    public SseEmitter subscribe(Long submissionId) {
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT_MS);
        CopyOnWriteArrayList<SseEmitter> list = emitters.computeIfAbsent(
                submissionId, k -> new CopyOnWriteArrayList<>());
        list.add(emitter);

        Runnable cleanup = () -> removeEmitter(submissionId, emitter);
        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(ex -> cleanup.run());
        return emitter;
    }

    public void publish(SubmissionResultResponse result) {
        if (result == null || result.id() == null) {
            return;
        }
        List<SseEmitter> list = emitters.get(result.id());
        if (list == null || list.isEmpty()) {
            return;
        }
        for (SseEmitter emitter : list) {
            try {
                emitter.send(SseEmitter.event()
                        .name("VERDICT_UPDATE")
                        .data(result));
                if (!"PENDING".equals(result.verdict())) {
                    emitter.complete();
                    removeEmitter(result.id(), emitter);
                }
            } catch (IOException | IllegalStateException ex) {
                log.debug("Removing disconnected SSE emitter for submission {}", result.id());
                removeEmitter(result.id(), emitter);
            }
        }
    }

    private void removeEmitter(Long submissionId, SseEmitter emitter) {
        CopyOnWriteArrayList<SseEmitter> list = emitters.get(submissionId);
        if (list != null) {
            list.remove(emitter);
            if (list.isEmpty()) {
                emitters.remove(submissionId, list);
            }
        }
    }
}
