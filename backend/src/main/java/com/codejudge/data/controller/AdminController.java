package com.codejudge.data.controller;

import com.codejudge.common.dto.AdminProblemDetailResponse;
import com.codejudge.common.dto.AnalyticsOverviewResponse;
import com.codejudge.data.service.ProblemService;
import com.codejudge.judge.JudgeMetrics;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ProblemService problemService;
    private final JudgeMetrics judgeMetrics;

    @GetMapping("/problems/{id}")
    public ResponseEntity<AdminProblemDetailResponse> getAdminProblem(@PathVariable Long id) {
        return ResponseEntity.ok(problemService.getAdminProblemById(id));
    }

    @GetMapping("/analytics")
    public ResponseEntity<AnalyticsOverviewResponse> getAnalyticsOverview() {
        return ResponseEntity.ok(problemService.getAnalyticsOverview(judgeMetrics.snapshot()));
    }
}
