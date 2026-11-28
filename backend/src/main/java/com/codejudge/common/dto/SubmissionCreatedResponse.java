package com.codejudge.common.dto;

public record SubmissionCreatedResponse(
        Long id,
        Long problemId,
        String studentName,
        String language,
        String verdict
) {
}
