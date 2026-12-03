package com.codejudge.data.controller;

import com.codejudge.auth.User;
import com.codejudge.common.dto.ProblemDetailResponse;
import com.codejudge.common.dto.ProblemSummaryResponse;
import com.codejudge.data.dto.CreateProblemRequest;
import com.codejudge.data.service.ProblemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    public ResponseEntity<List<ProblemSummaryResponse>> listProblems(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "difficulty", required = false) String difficulty,
            @RequestParam(name = "tag", required = false) String tag) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        return ResponseEntity.ok(problemService.getAllProblems(userId, search, difficulty, tag));
    }

    /**
     * 2. Get Problem Details (GET /api/problems/{id})
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProblemDetailResponse> getProblemDetails(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        return ResponseEntity.ok(problemService.getProblemById(id, userId));
    }

    /**
     * Create Problem (POST /api/problems) - INSTRUCTOR only
     */
    @PostMapping
    public ResponseEntity<ProblemDetailResponse> createProblem(@Valid @RequestBody CreateProblemRequest request) {
        ProblemDetailResponse created = problemService.createProblem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Update Problem (PUT /api/problems/{id}) - INSTRUCTOR only
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProblemDetailResponse> updateProblem(
            @PathVariable Long id,
            @Valid @RequestBody CreateProblemRequest request) {
        return ResponseEntity.ok(problemService.updateProblem(id, request));
    }

    /**
     * Delete Problem (DELETE /api/problems/{id}) - INSTRUCTOR only
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProblem(@PathVariable Long id) {
        problemService.deleteProblem(id);
        return ResponseEntity.noContent().build();
    }
}
