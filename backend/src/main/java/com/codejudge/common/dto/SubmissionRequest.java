package com.codejudge.common.dto;

public record SubmissionRequest(
        Long problemId,
        String studentName,
        String language,
        String sourceCode
) {
}
