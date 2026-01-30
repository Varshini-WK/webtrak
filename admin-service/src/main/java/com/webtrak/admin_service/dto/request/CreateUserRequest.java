package com.webtrak.admin_service.dto.request;

import com.webtrak.admin_service.enum_.UserType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO for creating a new user
 * Only Admin can create users (requires admin password in Authorization header)
 */
@Data
public class CreateUserRequest {

    @NotBlank(message = "Employee ID is required")
    private String employeeId;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotNull(message = "User type is required")
    private UserType userType;

    private String phone;
    private String department;
    private String designation;
}

