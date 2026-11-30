package com.codejudge.plagiarism;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PlagiarismReviewRequest(
        @NotNull Long submissionAId,
        @NotNull Long submissionBId,
        @NotBlank String status,
        String notes
) {
}
