package com.codejudge.common.dto;

public record PlagiarismPairResponse(
        Long submissionAId,
        Long submissionBId,
        String studentA,
        String studentB,
        Double similarityPercent
) {
}
