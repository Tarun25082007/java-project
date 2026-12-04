package com.codejudge.plagiarism;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PlagiarismReviewRequest(
        @NotNull Long submissionAId,
        @NotNull Long submissionBId,
        @NotBlank @Size(max = 32) String status,
        @Size(max = 4000) String notes
) {
}
