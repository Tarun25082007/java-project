package com.codejudge.data.controller;

import com.codejudge.auth.User;
import com.codejudge.common.dto.PageResponse;
import com.codejudge.common.dto.RunCodeRequest;
import com.codejudge.common.dto.RunCodeResponse;
import com.codejudge.common.dto.SubmissionCreatedResponse;
import com.codejudge.common.dto.SubmissionRequest;
import com.codejudge.common.dto.SubmissionResultResponse;
import com.codejudge.common.dto.SubmissionSummaryResponse;
import com.codejudge.data.service.SubmissionEventBus;
import com.codejudge.data.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;
    private final SubmissionEventBus eventBus;

    public SubmissionController(SubmissionService submissionService) {
        this(submissionService, null);
    }

    @Autowired
    public SubmissionController(SubmissionService submissionService, SubmissionEventBus eventBus) {
        this.submissionService = submissionService;
        this.eventBus = eventBus;
    }

    /**
     * 3. Submit Code (POST /api/submissions)
     */
    @PostMapping
    public ResponseEntity<SubmissionCreatedResponse> submitCode(@Valid @RequestBody SubmissionRequest request) {
        SubmissionCreatedResponse response = submissionService.createSubmission(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 3b. Run Code against sample test cases or custom input (POST /api/submissions/run)
     */
    @PostMapping("/run")
    public ResponseEntity<RunCodeResponse> runCode(@Valid @RequestBody RunCodeRequest request) {
        return ResponseEntity.ok(submissionService.runCode(request));
    }

    /**
     * 4. Get Submission Result (GET /api/submissions/{id})
     */
    @GetMapping("/{id}")
    public ResponseEntity<SubmissionResultResponse> getSubmissionResult(@PathVariable Long id) {
        return ResponseEntity.ok(submissionService.getSubmissionResult(id));
    }

    /**
     * 4b. Stream Submission Verdict Updates (GET /api/submissions/{id}/stream)
     */
    @GetMapping(value = "/{id}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamSubmissionResult(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        Long ownerUserId = submissionService.getSubmissionOwnerId(id);
        boolean isInstructor = currentUser != null && "INSTRUCTOR".equalsIgnoreCase(currentUser.getRole());
        Long viewerUserId = currentUser != null ? currentUser.getId() : null;
        if (currentUser != null && !isInstructor && (ownerUserId == null || !Objects.equals(ownerUserId, viewerUserId))) {
            throw new AccessDeniedException("You are not authorized to stream this submission");
        }
        SseEmitter emitter = eventBus != null
                ? eventBus.subscribe(id, viewerUserId, isInstructor)
                : new SseEmitter(120_000L);
        try {
            SubmissionResultResponse current = submissionService.getSubmissionResult(id);
            emitter.send(SseEmitter.event().name("VERDICT_UPDATE").data(current));
            if (!"PENDING".equals(current.verdict())) {
                CompletableFuture.runAsync(
                        emitter::complete,
                        CompletableFuture.delayedExecutor(50, TimeUnit.MILLISECONDS, r -> Thread.ofVirtual().start(r)));
            }
        } catch (RuntimeException ex) {
            emitter.completeWithError(ex);
            throw ex;
        } catch (IOException ex) {
            emitter.completeWithError(ex);
        }
        return emitter;
    }

    /**
     * List Submissions (GET /api/submissions?problemId=&verdict=&language=&mine=&page=0&size=20)
     */
    @GetMapping
    public ResponseEntity<PageResponse<SubmissionSummaryResponse>> getSubmissions(
            @RequestParam(name = "problemId", required = false) Long problemId,
            @RequestParam(name = "verdict", required = false) String verdict,
            @RequestParam(name = "language", required = false) String language,
            @RequestParam(name = "mine", defaultValue = "false") boolean mine,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(submissionService.getSubmissions(problemId, verdict, language, mine, page, size));
    }
}
