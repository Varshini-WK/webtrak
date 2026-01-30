package com.webtrak.admin_service.controller;

import com.webtrak.admin_service.dto.request.AssignRoleRequest;
import com.webtrak.admin_service.dto.request.CreateUserRequest;
import com.webtrak.admin_service.dto.request.UpdateUserRequest;
import com.webtrak.admin_service.dto.request.UserSearchRequest;
import com.webtrak.admin_service.dto.request.ValidateCredentialsRequest;
import com.webtrak.admin_service.dto.response.UserInfoResponse;
import com.webtrak.admin_service.dto.response.UserListResponse;
import com.webtrak.admin_service.dto.response.UserResponse;
import com.webtrak.admin_service.enum_.Role;
import com.webtrak.admin_service.service.FileUploadService;
import com.webtrak.admin_service.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * User Controller
 * REST API endpoints for user management
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "User Management", description = "APIs for user management operations")
public class UserController {

    private final UserService userService;
    private final FileUploadService fileUploadService;

    @Value("${admin.password}")
    private String adminPassword;

    /**
     * Public signup endpoint
     * Allows users to register themselves (no authentication required)
     */
    @PostMapping("/public/signup")
    @Operation(summary = "Public signup", description = "Register a new user account. No authentication required.")
    public ResponseEntity<UserResponse> publicSignup(@Valid @RequestBody CreateUserRequest request) {
        log.info("Public signup request for email: {}", request.getEmail());
        // Use "system" as createdBy for public signups
        UserResponse response = userService.createUser(request, "system");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Create user
     * Only Admin can create users (requires admin password in Authorization header)
     */
    @PostMapping
    @Operation(summary = "Create a new user", description = "Only Admin can create users. Requires admin password in Authorization header.")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody CreateUserRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            Authentication authentication) {

        // Validate admin password
        if (authHeader == null || !authHeader.equals("Bearer " + adminPassword)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String createdBy = authentication != null ? authentication.getName() : "admin";
        UserResponse response = userService.createUser(request, createdBy);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get user by email or employee ID
     */
    @GetMapping("/search")
    @Operation(summary = "Get user by email or employee ID")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UserResponse> getUserByEmailOrEmployeeId(
            @RequestParam String emailOrEmployeeId) {
        UserResponse response = userService.getUserByEmailOrEmployeeId(emailOrEmployeeId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get user by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        UserResponse response = userService.getUserById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Update user profile
     * Users can update their own profile
     * HR can update employee profiles
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update user profile", description = "Users can update their own profile. HR can update employee profiles.")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request,
            Authentication authentication) {
        String currentUserEmail = authentication.getName();
        UserResponse response = userService.updateUser(id, request, currentUserEmail);
        return ResponseEntity.ok(response);
    }

    /**
     * Assign role to user
     * Only ADMIN or HR can assign roles
     */
    @PostMapping("/{id}/roles")
    @Operation(summary = "Assign role to user", description = "Only ADMIN or HR can assign roles. Only HR and ADMIN roles can be assigned via API.")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<UserResponse> assignRole(
            @PathVariable Long id,
            @Valid @RequestBody AssignRoleRequest request,
            Authentication authentication) {
        String currentUserEmail = authentication.getName();
        UserResponse response = userService.assignRole(id, request, currentUserEmail);
        return ResponseEntity.ok(response);
    }

    /**
     * Search users with pagination
     * HR can view all employee profiles with pagination
     */
    @GetMapping
    @Operation(summary = "Search users with pagination", description = "HR can view all employee profiles with pagination. Filter by search term, user type, status.")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<UserListResponse> searchUsers(
            @ModelAttribute UserSearchRequest request) {
        UserListResponse response = userService.searchUsers(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Upload profile picture
     */
    @PostMapping(value = "/{id}/profile-picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload profile picture", description = "Users can upload their own profile picture. Max file size: 10MB.")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UserResponse> uploadProfilePicture(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        try {
            String fileUrl = fileUploadService.uploadProfilePicture(file, id);
            UserResponse response = userService.uploadProfilePicture(id, fileUrl);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error uploading profile picture: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Validate credentials (internal endpoint for auth-service)
     * This endpoint is used by auth-service to validate user credentials
     */
    @PostMapping("/validate-credentials")
    @Operation(summary = "Validate credentials", description = "Internal endpoint for auth-service to validate user credentials")
    public ResponseEntity<UserInfoResponse> validateCredentials(@RequestBody ValidateCredentialsRequest request) {
        UserInfoResponse response = userService.validateCredentials(request);
        return ResponseEntity.ok(response);
    }
}

