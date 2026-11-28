package com.codejudge.common.dto;

import java.util.List;

public record SubmissionResultResponse(
        Long id,
        Long problemId,
        String studentName,
        String language,
        String verdict,
        Long executionTimeMs,
        String compileOutput,
        List<TestCaseResultResponse> testCaseResults
) {
}
