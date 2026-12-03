package com.codejudge.common.dto;

public record SubmissionTelemetryRequest(
        Long codingDurationMs,
        Integer keystrokeCount,
        Integer pasteCount,
        Integer pastedChars,
        Integer largestPasteChars,
        Integer tabBlurCount
) {
}
