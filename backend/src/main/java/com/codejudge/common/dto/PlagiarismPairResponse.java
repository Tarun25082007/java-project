package com.codejudge.common.dto;

public record PlagiarismPairResponse(
        Long submissionAId,
        Long submissionBId,
        String studentA,
        String studentB,
        String language,
        Double similarityPercent,
        String reviewStatus,
        String reviewNotes,
        Integer matchedLineCount
) {
}
