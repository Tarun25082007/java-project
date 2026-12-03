package com.codejudge.data.model;

import com.codejudge.auth.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "submissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String studentName;

    @Column(nullable = false, length = 32)
    private String language; // JAVA, C, PYTHON

    @Column(columnDefinition = "TEXT", nullable = false)
    private String sourceCode;

    @Column(nullable = false, length = 64)
    private String verdict; // PENDING, ACCEPTED, WRONG_ANSWER, COMPILATION_ERROR, TIME_LIMIT_EXCEEDED, RUNTIME_ERROR

    private Long executionTimeMs;

    @Column(columnDefinition = "TEXT")
    private String compileOutput;

    private Integer passedCount;

    private Integer totalCount;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private Long codingDurationMs;

    private Integer keystrokeCount;

    private Integer pasteCount;

    private Integer pastedChars;

    private Integer largestPasteChars;

    private Integer tabBlurCount;

    private Integer integrityScore;

    @Column(length = 16)
    private String integrityLevel;

    @Column(length = 512)
    private String integritySignals;

    @Column(name = "lab_id")
    private Long labId;

    @OneToMany(mappedBy = "submission", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<SubmissionTestCaseResult> testCaseResults = new ArrayList<>();

    public void addTestCaseResult(SubmissionTestCaseResult result) {
        testCaseResults.add(result);
        result.setSubmission(this);
    }
}
