package com.codejudge.common.dto;

import java.util.List;
import java.util.Map;

public record AdminProblemDetailResponse(
        Long id,
        String title,
        String description,
        String difficulty,
        Integer timeLimitMs,
        Integer memoryLimitMb,
        List<String> tags,
        String constraints,
        Map<String, String> starterCode,
        List<AdminTestCaseResponse> testCases
) {
    public record AdminTestCaseResponse(
            Long id,
            String input,
            String expectedOutput,
            Boolean sample
    ) {
    }
}
