package com.webtrak.admin_service.dto.request;

import com.webtrak.admin_service.enum_.UserStatus;
import com.webtrak.admin_service.enum_.UserType;
import lombok.Data;

/**
 * DTO for searching/filtering users
 * Used by HR to view employee profiles with pagination
 */
@Data
public class UserSearchRequest {

    private String searchTerm; // Search by email, employee ID, name
    private UserType userType;
    private UserStatus status;
    private Integer page = 0;
    private Integer size = 20;
}

