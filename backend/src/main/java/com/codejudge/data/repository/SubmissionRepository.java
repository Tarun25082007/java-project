package com.codejudge.data.repository;

import com.codejudge.data.model.Submission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    List<Submission> findByProblemId(Long problemId);

    List<Submission> findByProblemIdOrderByCreatedAtDesc(Long problemId);

    @Query("""
            SELECT s FROM Submission s
            LEFT JOIN FETCH s.user
            WHERE s.problem.id = :problemId
            ORDER BY s.createdAt DESC, s.id DESC
            """)
    List<Submission> findByProblemIdWithUserOrderByCreatedAtDesc(@Param("problemId") Long problemId);

    List<Submission> findByLabIdOrderByCreatedAtDesc(Long labId);

    List<Submission> findByLabIdAndUserIdOrderByCreatedAtDesc(Long labId, Long userId);

    @Query("""
            SELECT s FROM Submission s
            JOIN FETCH s.problem
            LEFT JOIN FETCH s.user
            WHERE s.labId = :labId
            ORDER BY s.createdAt DESC
            """)
    List<Submission> findByLabIdWithUserOrderByCreatedAtDesc(@Param("labId") Long labId);

    @Query("SELECT s.user.id FROM Submission s WHERE s.id = :id")
    Optional<Long> findOwnerUserIdById(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Submission s SET s.labId = null WHERE s.labId = :labId")
    void clearLabId(@Param("labId") Long labId);

    @Query("""
            SELECT s FROM Submission s
            JOIN FETCH s.problem p
            LEFT JOIN FETCH s.user
            LEFT JOIN FETCH s.testCaseResults
            WHERE s.id = :id
            """)
    Optional<Submission> findByIdWithResults(@Param("id") Long id);

    @Query("""
            SELECT DISTINCT s FROM Submission s
            JOIN FETCH s.problem p
            LEFT JOIN FETCH s.user
            LEFT JOIN FETCH s.testCaseResults
            WHERE p.id = :problemId
              AND (:userId IS NULL OR s.user.id = :userId)
            ORDER BY s.createdAt DESC, s.id DESC
            """)
    List<Submission> findByProblemIdWithDetailsOrderByCreatedAtDesc(
            @Param("problemId") Long problemId,
            @Param("userId") Long userId);

    default List<Submission> findByProblemIdWithDetailsOrderByCreatedAtDesc(Long problemId) {
        return findByProblemIdWithDetailsOrderByCreatedAtDesc(problemId, null);
    }

    @Query(
            value = """
                    SELECT s FROM Submission s
                    JOIN FETCH s.problem p
                    WHERE (:problemId IS NULL OR p.id = :problemId)
                      AND (:userId IS NULL OR s.user.id = :userId)
                      AND (:language IS NULL OR s.language = :language)
                      AND (:verdict IS NULL
                           OR (:maskActiveExamVerdicts = true AND s.labId IS NOT NULL AND EXISTS (
                               SELECT 1 FROM Lab l
                               WHERE l.id = s.labId
                                 AND l.hideVerdictsUntilEnd = true
                                 AND l.endTime > :now
                           ) AND ((:verdict = 'PENDING' AND s.verdict = 'PENDING')
                               OR (:verdict = 'SUBMITTED' AND s.verdict <> 'PENDING')))
                           OR ((:maskActiveExamVerdicts = false OR s.labId IS NULL OR NOT EXISTS (
                               SELECT 1 FROM Lab l
                               WHERE l.id = s.labId
                                 AND l.hideVerdictsUntilEnd = true
                                 AND l.endTime > :now
                           )) AND s.verdict = :verdict))
                    ORDER BY s.createdAt DESC, s.id DESC
                    """,
            countQuery = """
                    SELECT COUNT(s) FROM Submission s
                    WHERE (:problemId IS NULL OR s.problem.id = :problemId)
                      AND (:userId IS NULL OR s.user.id = :userId)
                      AND (:language IS NULL OR s.language = :language)
                      AND (:verdict IS NULL
                           OR (:maskActiveExamVerdicts = true AND s.labId IS NOT NULL AND EXISTS (
                               SELECT 1 FROM Lab l
                               WHERE l.id = s.labId
                                 AND l.hideVerdictsUntilEnd = true
                                 AND l.endTime > :now
                           ) AND ((:verdict = 'PENDING' AND s.verdict = 'PENDING')
                               OR (:verdict = 'SUBMITTED' AND s.verdict <> 'PENDING')))
                           OR ((:maskActiveExamVerdicts = false OR s.labId IS NULL OR NOT EXISTS (
                               SELECT 1 FROM Lab l
                               WHERE l.id = s.labId
                                 AND l.hideVerdictsUntilEnd = true
                                 AND l.endTime > :now
                           )) AND s.verdict = :verdict))
                    """
    )
    Page<Submission> findFiltered(
            @Param("problemId") Long problemId,
            @Param("userId") Long userId,
            @Param("verdict") String verdict,
            @Param("language") String language,
            @Param("maskActiveExamVerdicts") boolean maskActiveExamVerdicts,
            @Param("now") LocalDateTime now,
            Pageable pageable
    );

    default Page<Submission> findFiltered(
            Long problemId,
            Long userId,
            String verdict,
            String language,
            Pageable pageable) {
        return findFiltered(problemId, userId, verdict, language, false, LocalDateTime.now(), pageable);
    }

    @Query("""
            SELECT DISTINCT s.problem.id FROM Submission s
            WHERE s.user.id = :userId
              AND s.verdict = 'ACCEPTED'
              AND (s.labId IS NULL OR NOT EXISTS (
                  SELECT 1 FROM Lab l
                  WHERE l.id = s.labId
                    AND l.hideVerdictsUntilEnd = true
                    AND l.endTime > :now
              ))
            """)
    List<Long> findSolvedProblemIdsByUserId(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    default List<Long> findSolvedProblemIdsByUserId(Long userId) {
        return findSolvedProblemIdsByUserId(userId, LocalDateTime.now());
    }

    @Query("SELECT DISTINCT s.problem.id FROM Submission s WHERE s.user.id = :userId")
    List<Long> findAttemptedProblemIdsByUserId(@Param("userId") Long userId);

    @Query("""
            SELECT s.problem.id,
                   COUNT(s),
                   SUM(CASE WHEN s.verdict = 'ACCEPTED' THEN 1 ELSE 0 END)
            FROM Submission s
            GROUP BY s.problem.id
            """)
    List<Object[]> aggregateStatsByProblem();

    @Query("""
            SELECT s.problem.id,
                   COUNT(s),
                   SUM(CASE WHEN s.verdict = 'ACCEPTED' THEN 1 ELSE 0 END)
            FROM Submission s
            WHERE (s.labId IS NULL OR NOT EXISTS (
                SELECT 1 FROM Lab l
                WHERE l.id = s.labId
                  AND l.hideVerdictsUntilEnd = true
                  AND l.endTime > :now
            ))
            GROUP BY s.problem.id
            """)
    List<Object[]> aggregateStatsByProblem(@Param("now") LocalDateTime now);

    @Query("""
            SELECT s.problem.id,
                   COUNT(s),
                   SUM(CASE WHEN s.verdict = 'ACCEPTED' THEN 1 ELSE 0 END)
            FROM Submission s
            WHERE s.problem.id = :problemId
              AND (s.labId IS NULL OR NOT EXISTS (
                  SELECT 1 FROM Lab l
                  WHERE l.id = s.labId
                    AND l.hideVerdictsUntilEnd = true
                    AND l.endTime > :now
              ))
            GROUP BY s.problem.id
            """)
    List<Object[]> aggregateStatsByProblemId(@Param("problemId") Long problemId, @Param("now") LocalDateTime now);

    @Query("""
            SELECT s.verdict, COUNT(s)
            FROM Submission s
            GROUP BY s.verdict
            """)
    List<Object[]> aggregateVerdictCounts();

    @Query("""
            SELECT u.id,
                   u.username,
                   u.displayName,
                   COUNT(DISTINCT CASE WHEN s.verdict = 'ACCEPTED' THEN s.problem.id END),
                   COUNT(s),
                   SUM(CASE WHEN s.verdict = 'ACCEPTED' THEN 1 ELSE 0 END),
                   AVG(CASE WHEN s.verdict = 'ACCEPTED' THEN s.executionTimeMs END)
            FROM Submission s
            JOIN s.user u
            WHERE (s.labId IS NULL OR NOT EXISTS (
                SELECT 1 FROM Lab l
                WHERE l.id = s.labId
                  AND l.hideVerdictsUntilEnd = true
                  AND l.endTime > :now
            ))
            GROUP BY u.id, u.username, u.displayName
            ORDER BY COUNT(DISTINCT CASE WHEN s.verdict = 'ACCEPTED' THEN s.problem.id END) DESC,
                     COALESCE(AVG(CASE WHEN s.verdict = 'ACCEPTED' THEN s.executionTimeMs END), 999999999.0) ASC
            """)
    List<Object[]> aggregateLeaderboard(@Param("now") LocalDateTime now);

    default List<Object[]> aggregateLeaderboard() {
        return aggregateLeaderboard(LocalDateTime.now());
    }

    @Query("SELECT COUNT(s) FROM Submission s WHERE s.problem.id = :problemId")
    long countByProblemId(@Param("problemId") Long problemId);

    @Query("SELECT MAX(s.id) FROM Submission s WHERE s.problem.id = :problemId")
    Optional<Long> findMaxIdByProblemId(@Param("problemId") Long problemId);

    void deleteByProblemId(Long problemId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM SubmissionTestCaseResult r WHERE r.submission.id IN (SELECT s.id FROM Submission s WHERE s.problem.id = :problemId)")
    void deleteTestCaseResultsByProblemId(@Param("problemId") Long problemId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Submission s WHERE s.problem.id = :problemId")
    void bulkDeleteByProblemId(@Param("problemId") Long problemId);

    @Modifying
    @Query("UPDATE Submission s SET s.verdict = 'SYSTEM_ERROR', s.compileOutput = :msg WHERE s.verdict = 'PENDING'")
    int markPendingAsSystemError(@Param("msg") String msg);
}
