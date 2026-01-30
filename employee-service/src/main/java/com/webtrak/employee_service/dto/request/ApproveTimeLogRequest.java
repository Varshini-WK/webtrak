package com.webtrak.employee_service.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO for approving/rejecting time log
 */
@Data
public class ApproveTimeLogRequest {

    @NotNull(message = "Approval status is required")
    private Boolean isApproved;

    private String rejectionMessage; // Required if rejected
}

