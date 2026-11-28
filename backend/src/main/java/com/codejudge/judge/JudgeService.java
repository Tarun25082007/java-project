package com.codejudge.judge;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface JudgeService {

    /**
     * Synchronously compiles (if applicable) and evaluates source code against test cases.
     */
    JudgeResult evaluate(String language, String sourceCode, List<TestCaseInput> testCases);

    /**
     * Asynchronously evaluates source code on a Virtual Thread executor.
     */
    CompletableFuture<JudgeResult> evaluateAsync(String language, String sourceCode, List<TestCaseInput> testCases);
}
