package com.codejudge.data.controller;

import com.codejudge.common.dto.ProblemDetailResponse;
import com.codejudge.common.dto.ProblemSummaryResponse;
import com.codejudge.data.dto.CreateProblemRequest;
import com.codejudge.data.service.ProblemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/problems")
public class ProblemController {

    private final ProblemService problemService;

    public ProblemController(ProblemService problemService) {
        this.problemService = problemService;
    }

    /**
     * 1. List Problems (GET /api/problems)
     */
    @GetMapping
    public ResponseEntity<List<ProblemSummaryResponse>> listProblems() {
        return ResponseEntity.ok(problemService.getAllProblems());
    }

    /**
     * 2. Get Problem Details (GET /api/problems/{id})
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProblemDetailResponse> getProblemDetails(@PathVariable Long id) {
        return ResponseEntity.ok(problemService.getProblemById(id));
    }

    /**
     * Create Problem (POST /api/problems)
     */
    @PostMapping
    public ResponseEntity<ProblemDetailResponse> createProblem(@RequestBody CreateProblemRequest request) {
        ProblemDetailResponse created = problemService.createProblem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Update Problem (PUT /api/problems/{id})
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProblemDetailResponse> updateProblem(
            @PathVariable Long id,
            @RequestBody CreateProblemRequest request) {
        return ResponseEntity.ok(problemService.updateProblem(id, request));
    }

    /**
     * Delete Problem (DELETE /api/problems/{id})
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProblem(@PathVariable Long id) {
        problemService.deleteProblem(id);
        return ResponseEntity.noContent().build();
    }
}
