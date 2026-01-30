package com.webtrak.auth_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for signup response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SignupResponse {
    private String message;
    private Long userId;
    private String email;
    private String note; // e.g., "Please login to continue"
}

