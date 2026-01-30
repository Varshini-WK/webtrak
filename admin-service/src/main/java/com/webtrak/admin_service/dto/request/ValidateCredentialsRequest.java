package com.webtrak.admin_service.dto.request;

import lombok.Data;

/**
 * DTO for validating credentials (used by auth-service)
 */
@Data
public class ValidateCredentialsRequest {
    private String email;
    private String password;
}

