package com.codejudge.common.dto;

import java.util.List;

public record PlagiarismCompareResponse(
        Long submissionAId,
        Long submissionBId,
        String studentA,
        String studentB,
        String languageA,
        String languageB,
        String codeA,
        String codeB,
        List<Integer> matchedLinesA,
        List<Integer> matchedLinesB,
        Double similarityPercent,
        String reviewStatus,
        String reviewNotes,
        Double combinedRiskScore,
        SubmissionTelemetrySummary telemetryA,
        SubmissionTelemetrySummary telemetryB
) {
    public PlagiarismCompareResponse(
            Long submissionAId,
            Long submissionBId,
            String studentA,
            String studentB,
            String languageA,
            String languageB,
            String codeA,
            String codeB,
            List<Integer> matchedLinesA,
            List<Integer> matchedLinesB,
            Double similarityPercent,
            String reviewStatus,
            String reviewNotes) {
        this(submissionAId, submissionBId, studentA, studentB, languageA, languageB, codeA, codeB, matchedLinesA, matchedLinesB, similarityPercent, reviewStatus, reviewNotes, similarityPercent, null, null);
    }
}
