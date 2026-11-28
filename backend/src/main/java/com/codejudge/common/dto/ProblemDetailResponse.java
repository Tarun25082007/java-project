package com.codejudge.common.dto;

import java.util.List;

public record ProblemDetailResponse(
        Long id,
        String title,
        String description,
        String difficulty,
        Integer timeLimitMs,
        Integer memoryLimitMb,
        List<TestCaseSampleResponse> sampleTestCases
) {
}
