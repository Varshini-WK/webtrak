package com.webtrak.admin_service.dto.request;

import jakarta.validation.constraints.Email;
import lombok.Data;

/**
 * DTO for updating user profile
 * Users can update their own profile
 * HR can update employee profiles
 */
@Data
public class UpdateUserRequest {

    @Email(message = "Email must be valid")
    private String email;

    private String firstName;
    private String lastName;
    private String phone;
    private String department;
    private String designation;
}

