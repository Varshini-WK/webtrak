package com.webtrak.employee_service.dto.response;

import com.webtrak.employee_service.enum_.TimeLogStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for time log response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeLogResponse {

    private Long id;
    private Long userId;
    private Long projectId;
    private LocalDate logDate;
    private Double hours;
    private String description;
    private TimeLogStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

