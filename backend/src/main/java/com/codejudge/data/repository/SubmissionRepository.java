package com.codejudge.data.repository;

import com.codejudge.data.model.Submission;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    List<Submission> findByProblemId(Long problemId);

    @EntityGraph(attributePaths = {"testCaseResults", "problem"})
    List<Submission> findByProblemIdOrderByCreatedAtDesc(Long problemId);

    @EntityGraph(attributePaths = {"testCaseResults", "problem"})
    List<Submission> findTop100ByOrderByCreatedAtDesc();

    void deleteByProblemId(Long problemId);
}
