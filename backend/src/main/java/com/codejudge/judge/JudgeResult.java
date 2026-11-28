package com.codejudge.judge;

import java.util.List;

public record JudgeResult(
        String verdict,
        long executionTimeMs,
        String compileOutput,
        List<TestCaseOutcome> testCaseResults
) {
}
