package com.codejudge.data.dto;

import java.util.List;
import java.util.Map;

public record CreateProblemRequest(
        String title,
        String description,
        String difficulty,
        Integer timeLimitMs,
        Integer memoryLimitMb,
        List<String> tags,
        String constraints,
        Map<String, String> starterCode,
        List<CreateTestCaseRequest> testCases
) {
}
