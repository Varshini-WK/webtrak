package com.webtrak.employee_service.repository;

import com.webtrak.employee_service.entity.TimeLog;
import com.webtrak.employee_service.enum_.TimeLogStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository for TimeLog entity
 */
@Repository
public interface TimeLogRepository extends JpaRepository<TimeLog, Long> {

    List<TimeLog> findByUserId(Long userId);

    Page<TimeLog> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT tl FROM TimeLog tl WHERE " +
           "(:userId IS NULL OR tl.userId = :userId) AND " +
           "(:projectId IS NULL OR tl.projectId = :projectId) AND " +
           "(:status IS NULL OR tl.status = :status) AND " +
           "(:fromDate IS NULL OR tl.logDate >= :fromDate) AND " +
           "(:toDate IS NULL OR tl.logDate <= :toDate)")
    Page<TimeLog> searchTimeLogs(
            @Param("userId") Long userId,
            @Param("projectId") Long projectId,
            @Param("status") TimeLogStatus status,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            Pageable pageable
    );

    @Query("SELECT tl FROM TimeLog tl WHERE " +
           "tl.userId = :userId AND " +
           "tl.logDate = :date")
    List<TimeLog> findByUserIdAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    @Query("SELECT SUM(tl.hours) FROM TimeLog tl WHERE " +
           "tl.userId = :userId AND " +
           "tl.logDate = :date AND " +
           "tl.status = :status")
    Double getTotalHoursByUserAndDate(@Param("userId") Long userId, @Param("date") LocalDate date, @Param("status") TimeLogStatus status);
}

