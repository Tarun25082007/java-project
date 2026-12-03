package com.codejudge.common.dto;

import java.time.LocalDateTime;
import java.util.List;

public record SubmissionTimelineResponse(
        String studentA,
        String studentB,
        List<AttemptNode> attemptsA,
        List<AttemptNode> attemptsB
) {
    public record AttemptNode(
            Long submissionId,
            String verdict,
            String language,
            Integer passedCount,
            Integer totalCount,
            LocalDateTime createdAt,
            Double similarityFromPrevious,
            Integer integrityScore,
            String integrityLevel,
            List<String> integritySignals,
            boolean abruptJump,
            String jumpReason
    ) {
    }
}
