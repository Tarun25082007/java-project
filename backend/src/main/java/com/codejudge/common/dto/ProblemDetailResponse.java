package com.codejudge.common.dto;

import java.util.List;
import java.util.Map;

public record ProblemDetailResponse(
        Long id,
        String title,
        String description,
        String difficulty,
        Integer timeLimitMs,
        Integer memoryLimitMb,
        List<String> tags,
        String constraints,
        Map<String, String> starterCode,
        Double acceptanceRate,
        String userStatus,
        List<TestCaseSampleResponse> sampleTestCases,
        String problemType
) {
    public ProblemDetailResponse(
            Long id,
            String title,
            String description,
            String difficulty,
            Integer timeLimitMs,
            Integer memoryLimitMb,
            List<String> tags,
            String constraints,
            Map<String, String> starterCode,
            Double acceptanceRate,
            String userStatus,
            List<TestCaseSampleResponse> sampleTestCases) {
        this(id, title, description, difficulty, timeLimitMs, memoryLimitMb, tags, constraints, starterCode, acceptanceRate, userStatus, sampleTestCases, "STANDARD");
    }
}
