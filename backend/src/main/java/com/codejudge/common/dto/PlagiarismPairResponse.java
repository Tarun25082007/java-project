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
        Integer matchedLineCount,
        Double combinedRiskScore,
        SubmissionTelemetrySummary telemetryA,
        SubmissionTelemetrySummary telemetryB
) {
    public PlagiarismPairResponse(
            Long submissionAId,
            Long submissionBId,
            String studentA,
            String studentB,
            String language,
            Double similarityPercent,
            String reviewStatus,
            String reviewNotes,
            Integer matchedLineCount) {
        this(submissionAId, submissionBId, studentA, studentB, language, similarityPercent, reviewStatus, reviewNotes, matchedLineCount, similarityPercent, null, null);
    }
}
