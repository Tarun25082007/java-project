package com.codejudge.data.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "submission_test_case_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionTestCaseResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id", nullable = false)
    private Submission submission;

    private Long testCaseId;

    private Boolean passed;

    @Column(length = 64)
    private String verdict;

    private Long executionTimeMs;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String actualOutput;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String expectedOutput;

    @Column(nullable = false)
    @Builder.Default
    private boolean sample = false;
}
