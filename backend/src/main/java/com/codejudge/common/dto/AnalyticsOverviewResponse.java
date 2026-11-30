package com.codejudge.common.dto;

import com.codejudge.judge.JudgeMetrics;

import java.util.List;
import java.util.Map;

public record AnalyticsOverviewResponse(
        long totalProblems,
        long totalSubmissions,
        double overallAcceptanceRate,
        Map<String, Long> verdictCounts,
        List<ProblemStatsDto> problemStats,
        JudgeMetrics.MetricsSnapshot judgeMetrics
) {
    public record ProblemStatsDto(
            Long problemId,
            String title,
            String difficulty,
            long totalSubmissions,
            long acceptedSubmissions,
            double acceptanceRate
    ) {
    }
}
