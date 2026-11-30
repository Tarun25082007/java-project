package com.codejudge.common.dto;

public record RunCodeRequest(
        Long problemId,
        String language,
        String sourceCode,
        String customInput
) {
}
