package com.webtrak.auth_service.dto.request;

import lombok.Data;

/**
 * DTO for validating credentials with user-service
 */
@Data
public class ValidateCredentialsRequest {
    private String email;
    private String password;
}

