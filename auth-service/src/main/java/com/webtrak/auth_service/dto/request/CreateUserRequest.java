package com.webtrak.auth_service.dto.request;

import com.webtrak.auth_service.enum_.UserType;
import lombok.Data;

/**
 * DTO for creating user in user-service
 */
@Data
public class CreateUserRequest {
    private String employeeId;
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private UserType userType;
    private String phone;
    private String department;
    private String designation;
}

