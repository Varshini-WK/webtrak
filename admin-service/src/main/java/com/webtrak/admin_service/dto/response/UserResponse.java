package com.webtrak.admin_service.dto.response;

import com.webtrak.admin_service.enum_.Role;
import com.webtrak.admin_service.enum_.UserStatus;
import com.webtrak.admin_service.enum_.UserType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * DTO for user response
 * Never exposes password
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long id;
    private String employeeId;
    private String email;
    private String firstName;
    private String lastName;
    private UserType userType;
    private UserStatus status;
    private Set<Role> roles;
    private String profilePictureUrl;
    private String phone;
    private String department;
    private String designation;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

