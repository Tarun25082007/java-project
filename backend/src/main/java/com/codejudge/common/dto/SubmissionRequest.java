package com.codejudge.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubmissionRequest(
        @NotNull(message = "Problem ID is required")
        Long problemId,
        @Size(max = 128, message = "Student name must not exceed 128 characters")
        String studentName,
        @NotBlank(message = "Language is required")
        @Size(max = 32, message = "Language must not exceed 32 characters")
        String language,
        @NotBlank(message = "Source code is required")
        @Size(max = 131072, message = "Source code exceeds maximum allowed size")
        String sourceCode,
        SubmissionTelemetryRequest telemetry,
        Long labId
) {
    public SubmissionRequest(Long problemId, String studentName, String language, String sourceCode) {
        this(problemId, studentName, language, sourceCode, null, null);
    }

    public SubmissionRequest(
            Long problemId,
            String studentName,
            String language,
            String sourceCode,
            SubmissionTelemetryRequest telemetry) {
        this(problemId, studentName, language, sourceCode, telemetry, null);
    }
}
