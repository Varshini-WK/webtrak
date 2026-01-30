package com.webtrak.employee_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for leave balance response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveBalanceResponse {

    private Long userId;
    private Integer year;
    private Integer month;
    private Double primaryLeave;
    private Double secondaryLeave;
    private Double carryForward;
    private Double totalBalance; // Primary + Secondary + Carry Forward
}

