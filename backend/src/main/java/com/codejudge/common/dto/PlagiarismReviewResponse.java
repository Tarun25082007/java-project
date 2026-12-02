package com.codejudge.common.dto;

import java.time.LocalDateTime;

public record PlagiarismReviewResponse(
        Long id,
        Long problemId,
        Long submissionAId,
        Long submissionBId,
        String status,
        String notes,
        String reviewedBy,
        LocalDateTime updatedAt
) {
}
