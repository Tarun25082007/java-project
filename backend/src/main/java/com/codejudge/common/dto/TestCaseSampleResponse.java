package com.codejudge.common.dto;

public record TestCaseSampleResponse(
        Long id,
        String input,
        String expectedOutput
) {
}
