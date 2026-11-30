package com.codejudge.common.dto;

public record LeaderboardEntryResponse(
        int rank,
        Long userId,
        String username,
        String displayName,
        long solvedCount,
        long totalSubmissions,
        double acceptanceRate,
        double avgExecutionTimeMs
) {
}
