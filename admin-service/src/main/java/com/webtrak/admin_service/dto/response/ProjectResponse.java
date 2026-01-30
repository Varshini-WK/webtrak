package com.webtrak.admin_service.dto.response;

import com.webtrak.admin_service.enum_.ProjectType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for project response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectResponse {

    private Long id;
    private String projectCode;
    private String projectName;
    private ProjectType projectType;
    private String description;
    private Long managerId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

