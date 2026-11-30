package com.codejudge.judge;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface JudgeService {

    /**
     * Synchronously compiles (if applicable) and evaluates source code against test cases.
     */
    JudgeResult evaluate(String language, String sourceCode, List<TestCaseInput> testCases);

    /**
     * Synchronously compiles (if applicable) and evaluates source code with per-problem limits.
     */
    default JudgeResult evaluate(
            String language,
            String sourceCode,
            List<TestCaseInput> testCases,
            Integer timeLimitMs,
            Integer memoryLimitMb) {
        return evaluate(language, sourceCode, testCases);
    }

    /**
     * Asynchronously evaluates source code on a Virtual Thread executor.
     */
    CompletableFuture<JudgeResult> evaluateAsync(String language, String sourceCode, List<TestCaseInput> testCases);
}
