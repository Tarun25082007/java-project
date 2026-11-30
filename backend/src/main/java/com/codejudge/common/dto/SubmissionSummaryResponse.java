package com.codejudge.common.dto;

import java.time.LocalDateTime;

public record SubmissionSummaryResponse(
        Long id,
        Long problemId,
        String problemTitle,
        String studentName,
        String language,
        String verdict,
        Long executionTimeMs,
        Integer passedCount,
        Integer totalCount,
        LocalDateTime createdAt
) {
}
