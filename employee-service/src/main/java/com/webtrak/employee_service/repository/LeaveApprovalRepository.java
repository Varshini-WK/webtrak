package com.webtrak.employee_service.repository;

import com.webtrak.employee_service.entity.LeaveApproval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for LeaveApproval entity
 */
@Repository
public interface LeaveApprovalRepository extends JpaRepository<LeaveApproval, Long> {

    List<LeaveApproval> findByRequestId(Long requestId);

    @Query("SELECT la FROM LeaveApproval la WHERE " +
           "la.requestId = :requestId AND " +
           "la.approverId = :approverId AND " +
           "la.approverType = :approverType")
    Optional<LeaveApproval> findByRequestIdAndApprover(
            @Param("requestId") Long requestId,
            @Param("approverId") Long approverId,
            @Param("approverType") String approverType
    );

    @Query("SELECT la FROM LeaveApproval la WHERE " +
           "la.requestId = :requestId AND " +
           "la.approverType = 'MANAGER' AND " +
           "la.projectId = :projectId")
    Optional<LeaveApproval> findManagerApprovalByProject(
            @Param("requestId") Long requestId,
            @Param("projectId") Long projectId
    );
}

