package com.codejudge.labs;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface LabProblemRepository extends JpaRepository<LabProblem, Long> {

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM LabProblem lp WHERE lp.problem.id = :problemId")
    void deleteByProblemId(@Param("problemId") Long problemId);
}
