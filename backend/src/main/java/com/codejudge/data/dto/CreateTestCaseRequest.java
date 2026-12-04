package com.codejudge.data.dto;

import jakarta.validation.constraints.Size;

public record CreateTestCaseRequest(
        Long id,
        @Size(max = 262144) String input,
        @Size(max = 262144) String expectedOutput,
        Boolean sample
) {
}
