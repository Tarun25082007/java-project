package com.codejudge.judge;

public record TestCaseOutcome(
        int testCaseIndex,
        boolean passed,
        String verdict,
        long executionTimeMs,
        String actualOutput,
        String expectedOutput
) {
}
