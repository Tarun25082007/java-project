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

    @Lob
    @Column(columnDefinition = "TEXT", nullable = false)
    private String sourceCode;

    @Column(nullable = false, length = 64)
    private String verdict; // PENDING, ACCEPTED, WRONG_ANSWER, COMPILATION_ERROR, TIME_LIMIT_EXCEEDED, RUNTIME_ERROR

    private Long executionTimeMs;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String compileOutput;

    private Integer passedCount;

    private Integer totalCount;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "submission", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<SubmissionTestCaseResult> testCaseResults = new ArrayList<>();

    public void addTestCaseResult(SubmissionTestCaseResult result) {
        testCaseResults.add(result);
        result.setSubmission(this);
    }
}
