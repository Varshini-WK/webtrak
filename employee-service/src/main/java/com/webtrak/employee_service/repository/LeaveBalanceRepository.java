package com.webtrak.employee_service.repository;

import com.webtrak.employee_service.entity.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for LeaveBalance entity
 */
@Repository
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {

    Optional<LeaveBalance> findByUserIdAndYearAndMonth(Long userId, Integer year, Integer month);

    @Query("SELECT lb FROM LeaveBalance lb WHERE lb.userId = :userId AND lb.year = :year ORDER BY lb.month DESC")
    java.util.List<LeaveBalance> findByUserIdAndYear(@Param("userId") Long userId, @Param("year") Integer year);
}

