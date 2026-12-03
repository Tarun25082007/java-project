package com.codejudge.labs;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabEnrollmentRepository extends JpaRepository<LabEnrollment, Long> {

    boolean existsByLabIdAndUserId(Long labId, Long userId);

    long countByLabId(Long labId);

    @Query("SELECT e.lab.id, COUNT(e) FROM LabEnrollment e GROUP BY e.lab.id")
    List<Object[]> countGroupedByLabId();

    List<LabEnrollment> findByUserId(Long userId);

    List<LabEnrollment> findByLabId(Long labId);

    @Query("SELECT e FROM LabEnrollment e LEFT JOIN FETCH e.user WHERE e.lab.id = :labId")
    List<LabEnrollment> findByLabIdWithUser(@Param("labId") Long labId);

    void deleteByLabId(Long labId);
}
