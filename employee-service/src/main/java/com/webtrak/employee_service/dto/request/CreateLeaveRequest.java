package com.webtrak.employee_service.dto.request;

import com.webtrak.employee_service.enum_.LeaveType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * DTO for creating leave request
 */
@Data
public class CreateLeaveRequest {

    @NotNull(message = "Leave type is required")
    private LeaveType leaveType;

    @NotNull(message = "From date is required")
    private LocalDate fromDate;

    @NotNull(message = "To date is required")
    private LocalDate toDate;

    private Boolean isHalfDay = false;

    @Size(max = 200, message = "Comments cannot exceed 200 characters")
    private String comments;

    private String referenceFileUrl;
}

