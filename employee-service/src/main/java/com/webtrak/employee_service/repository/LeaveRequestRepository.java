package com.webtrak.employee_service.repository;

import com.webtrak.employee_service.entity.LeaveRequest;
import com.webtrak.employee_service.enum_.LeaveType;
import com.webtrak.employee_service.enum_.RequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository for LeaveRequest entity
 */
@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByUserId(Long userId);

    Page<LeaveRequest> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT lr FROM LeaveRequest lr WHERE " +
           "lr.userId = :userId AND " +
           "lr.status IN :statuses AND " +
           "((lr.fromDate <= :toDate AND lr.toDate >= :fromDate))")
    List<LeaveRequest> findOverlappingRequests(
            @Param("userId") Long userId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("statuses") List<RequestStatus> statuses
    );

    @Query("SELECT lr FROM LeaveRequest lr WHERE " +
           "(:userId IS NULL OR lr.userId = :userId) AND " +
           "(:leaveType IS NULL OR lr.leaveType = :leaveType) AND " +
           "(:status IS NULL OR lr.status = :status) AND " +
           "(:fromDate IS NULL OR lr.fromDate >= :fromDate) AND " +
           "(:toDate IS NULL OR lr.toDate <= :toDate)")
    Page<LeaveRequest> searchLeaveRequests(
            @Param("userId") Long userId,
            @Param("leaveType") LeaveType leaveType,
            @Param("status") RequestStatus status,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            Pageable pageable
    );

    @Query("SELECT lr FROM LeaveRequest lr WHERE " +
           "lr.fromDate = :date AND " +
           "lr.status = :status AND " +
           "lr.leaveType IN :leaveTypes")
    List<LeaveRequest> findPendingRequestsStartingToday(
            @Param("date") LocalDate date,
            @Param("status") RequestStatus status,
            @Param("leaveTypes") List<LeaveType> leaveTypes
    );
}

