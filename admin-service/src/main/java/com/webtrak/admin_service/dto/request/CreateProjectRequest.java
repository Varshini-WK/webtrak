package com.webtrak.admin_service.dto.request;

import com.webtrak.admin_service.enum_.ProjectType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO for creating a new project
 * Only ADMIN or HR can create projects
 */
@Data
public class CreateProjectRequest {

    @NotBlank(message = "Project code is required")
    private String projectCode;

    @NotBlank(message = "Project name is required")
    private String projectName;

    @NotNull(message = "Project type is required")
    private ProjectType projectType;

    private String description;
    private Long managerId;
}

