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
        String reviewNotes
) {
}
