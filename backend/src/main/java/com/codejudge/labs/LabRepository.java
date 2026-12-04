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

    @Query("""
            SELECT DISTINCT l FROM Lab l
            LEFT JOIN FETCH l.problems lp
            WHERE l.endTime >= :now
              AND (l.startTime > :now OR (l.accessCode IS NOT NULL AND TRIM(l.accessCode) <> ''))
            """)
    List<Lab> findGatedUpcomingOrActiveLabs(@Param("now") LocalDateTime now);

    @Query("""
            SELECT DISTINCT l FROM Lab l
            WHERE l.hideVerdictsUntilEnd = true
              AND l.startTime <= :now
              AND l.endTime > :now
              AND (l.accessCode IS NULL OR TRIM(l.accessCode) = ''
                   OR EXISTS (SELECT 1 FROM LabEnrollment e WHERE e.lab = l AND e.user.id = :userId))
            """)
    List<Lab> findActiveExamLabsForStudent(@Param("userId") Long userId, @Param("now") LocalDateTime now);
}
