package com.codejudge.data.controller;

import com.codejudge.common.dto.SubmissionCreatedResponse;
import com.codejudge.common.dto.SubmissionRequest;
import com.codejudge.common.dto.SubmissionResultResponse;
import com.codejudge.data.service.SubmissionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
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
     * 4. Get Submission Result (GET /api/submissions/{id})
     */
    @GetMapping("/{id}")
    public ResponseEntity<SubmissionResultResponse> getSubmissionResult(@PathVariable Long id) {
        return ResponseEntity.ok(submissionService.getSubmissionResult(id));
    }

    /**
     * List Submissions (GET /api/submissions or GET /api/submissions?problemId=1)
     */
    @GetMapping
    public ResponseEntity<List<SubmissionResultResponse>> getSubmissions(
            @RequestParam(name = "problemId", required = false) Long problemId) {
        if (problemId != null) {
            return ResponseEntity.ok(submissionService.getSubmissionsByProblem(problemId));
        }
        return ResponseEntity.ok(submissionService.getAllSubmissions());
    }
}
