package com.codejudge.plagiarism;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlagiarismReviewRepository extends JpaRepository<PlagiarismReview, Long> {

    List<PlagiarismReview> findByProblemId(Long problemId);

    Optional<PlagiarismReview> findByProblemIdAndSubmissionAIdAndSubmissionBId(
            Long problemId,
            Long submissionAId,
            Long submissionBId
    );

    void deleteByProblemId(Long problemId);
}
