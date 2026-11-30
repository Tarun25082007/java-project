package com.codejudge.common.dto;

import java.util.List;

public record RunCodeResponse(
        Long problemId,
        String language,
        String verdict,
        Long executionTimeMs,
        String compileOutput,
        List<TestCaseResultResponse> testCaseResults
) {
}
