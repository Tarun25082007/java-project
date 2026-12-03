package com.codejudge.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RunCodeRequest(
        Long problemId,
        @NotBlank(message = "Language is required")
        @Size(max = 32, message = "Language must not exceed 32 characters")
        String language,
        @NotBlank(message = "Source code is required")
        @Size(max = 131072, message = "Source code exceeds maximum allowed size")
        String sourceCode,
        @Size(max = 262144, message = "Custom input exceeds maximum allowed size")
        String customInput
) {
}
