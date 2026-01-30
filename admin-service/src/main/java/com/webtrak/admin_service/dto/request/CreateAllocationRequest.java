package com.webtrak.admin_service.dto.request;

import com.webtrak.admin_service.enum_.AllocationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

import java.time.LocalDate;

/**
 * DTO for creating allocation
 * Only HR can allocate employees
 */
@Data
public class CreateAllocationRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Project ID is required")
    private Long projectId;

    @NotNull(message = "Allocation type is required")
    private AllocationType allocationType;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    private LocalDate endDate;

    @NotNull(message = "Hours per day is required")
    @DecimalMin(value = "0.0", message = "Hours per day must be at least 0")
    @DecimalMax(value = "8.0", message = "Hours per day cannot exceed 8")
    private Double hoursPerDay;

    private String allocationRole; // PM, DM, AM, etc.
    private Boolean isManager = false;
    private LocalDate lockedInDate; // For LOCKED allocations
}

