package com.codejudge.data.dto;

public record CreateTestCaseRequest(
        Long id,
        String input,
        String expectedOutput,
        Boolean sample
) {
}
