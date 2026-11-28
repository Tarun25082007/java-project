package com.codejudge.data.dto;

public record CreateTestCaseRequest(
        String input,
        String expectedOutput,
        Boolean sample
) {
}
