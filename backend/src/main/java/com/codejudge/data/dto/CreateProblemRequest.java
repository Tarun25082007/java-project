package com.codejudge.data.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;

public record CreateProblemRequest(
        @Size(max = 255) String title,
        @Size(max = 65536) String description,
        @Size(max = 32) String difficulty,
        Integer timeLimitMs,
        Integer memoryLimitMb,
        @Size(max = 32) List<String> tags,
        @Size(max = 16384) String constraints,
        Map<String, String> starterCode,
        @Valid @Size(max = 200) List<CreateTestCaseRequest> testCases,
        @Size(max = 32) String problemType,
        Map<String, String> harnessCode
) {
    public CreateProblemRequest(
            String title,
            String description,
            String difficulty,
            Integer timeLimitMs,
            Integer memoryLimitMb,
            List<String> tags,
            String constraints,
            Map<String, String> starterCode,
            List<CreateTestCaseRequest> testCases) {
        this(title, description, difficulty, timeLimitMs, memoryLimitMb, tags, constraints, starterCode, testCases, "STANDARD", null);
    }
}
