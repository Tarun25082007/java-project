package com.codejudge.common.dto;

import java.time.LocalDateTime;
import java.util.List;

public record SubmissionResultResponse(
        Long id,
        Long problemId,
        String problemTitle,
        String studentName,
        String language,
        String sourceCode,
        String verdict,
        Long executionTimeMs,
        String compileOutput,
        Integer passedCount,
        Integer totalCount,
        LocalDateTime createdAt,
        List<TestCaseResultResponse> testCaseResults,
        SubmissionTelemetrySummary telemetry
) {
    public SubmissionResultResponse(
            Long id,
            Long problemId,
            String problemTitle,
            String studentName,
            String language,
            String sourceCode,
            String verdict,
            Long executionTimeMs,
            String compileOutput,
            Integer passedCount,
            Integer totalCount,
            LocalDateTime createdAt,
            List<TestCaseResultResponse> testCaseResults) {
        this(id, problemId, problemTitle, studentName, language, sourceCode, verdict, executionTimeMs, compileOutput, passedCount, totalCount, createdAt, testCaseResults, null);
    }
}
