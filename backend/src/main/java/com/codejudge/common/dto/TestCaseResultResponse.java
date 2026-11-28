package com.codejudge.common.dto;

public record TestCaseResultResponse(
        Long testCaseId,
        Boolean passed,
        String verdict,
        Long executionTimeMs,
        String actualOutput,
        String expectedOutput
) {
}
