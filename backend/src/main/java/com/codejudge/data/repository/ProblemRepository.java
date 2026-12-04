package com.codejudge.data.repository;

import com.codejudge.data.model.Problem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProblemRepository extends JpaRepository<Problem, Long> {
    boolean existsByTitle(String title);

    Optional<Problem> findByTitle(String title);
}
