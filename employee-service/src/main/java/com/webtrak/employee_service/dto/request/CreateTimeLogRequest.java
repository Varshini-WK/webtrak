package com.webtrak.employee_service.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * DTO for creating time log entry
 */
@Data
public class CreateTimeLogRequest {

    @NotNull(message = "Project ID is required")
    private Long projectId;

    @NotNull(message = "Log date is required")
    private LocalDate logDate;

    @NotNull(message = "Hours is required")
    @DecimalMin(value = "0.0", message = "Hours must be at least 0")
    @DecimalMax(value = "3.0", message = "Hours cannot exceed 3 per entry")
    private Double hours;

    private String description;
}

