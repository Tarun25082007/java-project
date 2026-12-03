package com.codejudge.common.dto;

import java.util.List;

public record SubmissionTelemetrySummary(
        Long codingDurationMs,
        Integer keystrokeCount,
        Integer pasteCount,
        Integer pastedChars,
        Integer largestPasteChars,
        Integer tabBlurCount,
        Integer integrityScore,
        String integrityLevel,
        List<String> integritySignals
) {
}
