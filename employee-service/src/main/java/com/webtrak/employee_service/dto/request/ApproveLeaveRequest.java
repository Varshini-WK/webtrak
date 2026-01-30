package com.webtrak.employee_service.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO for approving/rejecting leave request
 */
@Data
public class ApproveLeaveRequest {

    @NotNull(message = "Approval status is required")
    private Boolean isApproved;

    private String rejectionMessage; // Required if rejected
    private Long projectId; // For manager approvals
}

