package com.codejudge.common.dto;

public record ProblemSummaryResponse(
        Long id,
        String title,
        String difficulty,
        Integer timeLimitMs,
        Integer memoryLimitMb
) {
}
