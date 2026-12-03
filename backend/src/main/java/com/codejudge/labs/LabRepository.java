package com.codejudge.labs;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LabRepository extends JpaRepository<Lab, Long> {

    @EntityGraph(attributePaths = "problems")
    List<Lab> findAllByOrderByStartTimeDesc();

    boolean existsByTitle(String title);

    @Query("""
            SELECT DISTINCT l FROM Lab l
            JOIN l.problems lp
            WHERE lp.problem.id = :problemId
              AND l.startTime <= :now
              AND l.endTime >= :now
            """)
    List<Lab> findActiveLabsByProblemId(
            @Param("problemId") Long problemId,
            @Param("now") LocalDateTime now);

    @Query("""
            SELECT DISTINCT l FROM Lab l
            LEFT JOIN FETCH l.problems lp
            LEFT JOIN FETCH lp.problem p
            WHERE l.id = :id
            """)
    Optional<Lab> findByIdWithProblems(@Param("id") Long id);
}
