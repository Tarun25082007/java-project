package com.codejudge.data.controller;

import com.codejudge.common.dto.PageResponse;
import com.codejudge.common.dto.RunCodeRequest;
import com.codejudge.common.dto.RunCodeResponse;
import com.codejudge.common.dto.SubmissionCreatedResponse;
import com.codejudge.common.dto.SubmissionRequest;
import com.codejudge.common.dto.SubmissionResultResponse;
import com.codejudge.common.dto.SubmissionSummaryResponse;
import com.codejudge.data.service.SubmissionEventBus;
import com.codejudge.data.service.SubmissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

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
    public ResponseEntity<SubmissionCreatedResponse> submitCode(@RequestBody SubmissionRequest request) {
        SubmissionCreatedResponse response = submissionService.createSubmission(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 3b. Run Code against sample test cases or custom input (POST /api/submissions/run)
     */
    @PostMapping("/run")
    public ResponseEntity<RunCodeResponse> runCode(@RequestBody RunCodeRequest request) {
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
    public SseEmitter streamSubmissionResult(@PathVariable Long id) {
        SubmissionResultResponse current = submissionService.getSubmissionResult(id);
        SseEmitter emitter = eventBus != null ? eventBus.subscribe(id) : new SseEmitter(120_000L);
        try {
            emitter.send(SseEmitter.event().name("VERDICT_UPDATE").data(current));
            if (!"PENDING".equals(current.verdict())) {
                emitter.complete();
            }
        } catch (IOException | IllegalStateException ex) {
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
