package com.codejudge.data.dto;

import java.util.List;

public record CreateProblemRequest(
        String title,
        String description,
        String difficulty,
        Integer timeLimitMs,
        Integer memoryLimitMb,
        List<CreateTestCaseRequest> testCases
) {
}
