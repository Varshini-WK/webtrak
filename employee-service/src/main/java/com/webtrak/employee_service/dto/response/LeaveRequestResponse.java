package com.webtrak.employee_service.dto.response;

import com.webtrak.employee_service.enum_.LeaveType;
import com.webtrak.employee_service.enum_.RequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for leave request response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveRequestResponse {

    private Long id;
    private Long userId;
    private LeaveType leaveType;
    private LocalDate fromDate;
    private LocalDate toDate;
    private Boolean isHalfDay;
    private String comments;
    private RequestStatus status;
    private String referenceFileUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

