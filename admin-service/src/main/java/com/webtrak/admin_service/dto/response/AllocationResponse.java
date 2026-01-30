package com.webtrak.admin_service.dto.response;

import com.webtrak.admin_service.enum_.AllocationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for allocation response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AllocationResponse {

    private Long id;
    private Long userId;
    private Long projectId;
    private AllocationType allocationType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double hoursPerDay;
    private String allocationRole;
    private Boolean isManager;
    private Boolean isActive;
    private LocalDate lockedInDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

