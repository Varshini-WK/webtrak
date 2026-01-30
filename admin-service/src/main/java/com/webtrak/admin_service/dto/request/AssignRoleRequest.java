package com.webtrak.admin_service.dto.request;

import com.webtrak.admin_service.enum_.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO for assigning roles to users
 * Only ADMIN or HR can assign roles
 * Only HR and ADMIN roles can be assigned via API
 */
@Data
public class AssignRoleRequest {

    @NotNull(message = "Role is required")
    private Role role;
}

