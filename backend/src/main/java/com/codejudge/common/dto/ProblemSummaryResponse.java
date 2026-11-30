package com.codejudge.common.dto;

import java.util.List;

public record ProblemSummaryResponse(
        Long id,
        String title,
        String difficulty,
        Integer timeLimitMs,
        Integer memoryLimitMb,
        List<String> tags,
        Double acceptanceRate,
        Long totalSubmissions,
        String userStatus
) {
}
