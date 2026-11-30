package com.codejudge.plagiarism;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "plagiarism_reviews",
        uniqueConstraints = @UniqueConstraint(columnNames = {"problem_id", "submission_a_id", "submission_b_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlagiarismReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "problem_id", nullable = false)
    private Long problemId;

    @Column(name = "submission_a_id", nullable = false)
    private Long submissionAId;

    @Column(name = "submission_b_id", nullable = false)
    private Long submissionBId;

    @Column(nullable = false, length = 32)
    @Builder.Default
    private String status = "PENDING"; // PENDING, CONFIRMED, DISMISSED

    @Lob
    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(length = 128)
    private String reviewedBy;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
