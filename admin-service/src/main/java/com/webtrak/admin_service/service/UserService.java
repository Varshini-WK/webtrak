package com.webtrak.admin_service.service;

import com.webtrak.admin_service.dto.request.AssignRoleRequest;
import com.webtrak.admin_service.dto.request.CreateUserRequest;
import com.webtrak.admin_service.dto.request.UpdateUserRequest;
import com.webtrak.admin_service.dto.request.UserSearchRequest;
import com.webtrak.admin_service.dto.request.ValidateCredentialsRequest;
import com.webtrak.admin_service.dto.response.UserInfoResponse;
import com.webtrak.admin_service.dto.response.UserListResponse;
import com.webtrak.admin_service.dto.response.UserResponse;
import com.webtrak.admin_service.entity.User;
import com.webtrak.admin_service.enum_.Role;
import com.webtrak.admin_service.enum_.UserStatus;
import com.webtrak.admin_service.exception.ResourceNotFoundException;
import com.webtrak.admin_service.exception.UnauthorizedException;
import com.webtrak.admin_service.repository.UserRepository;
import com.webtrak.admin_service.util.JwtUtil;
import com.webtrak.admin_service.util.KafkaProducerUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

/**
 * User Service
 * Handles all user-related business logic
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final KafkaProducerUtil kafkaProducerUtil;

    /**
     * Create a new user
     * Only Admin can create users (requires admin password validation)
     */
    @Transactional
    public UserResponse createUser(CreateUserRequest request, String createdBy) {
        log.info("Creating user with email: {}", request.getEmail());

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("User with email " + request.getEmail() + " already exists");
        }

        // Check if employee ID already exists
        if (userRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new IllegalArgumentException("User with employee ID " + request.getEmployeeId() + " already exists");
        }

        // Create user entity
        User user = User.builder()
                .employeeId(request.getEmployeeId())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .userType(request.getUserType())
                .status(UserStatus.ACTIVE)
                .phone(request.getPhone())
                .department(request.getDepartment())
                .designation(request.getDesignation())
                .createdBy(createdBy)
                .build();

        // Add default role
        user.addRole(Role.ROLE_EMPLOYEE);

        // Save user
        User savedUser = userRepository.save(user);

        // Publish user created event to Kafka
        kafkaProducerUtil.sendMessage("user.created", savedUser.getId().toString(), 
            "User created: " + savedUser.getEmail());

        log.info("User created successfully with ID: {}", savedUser.getId());
        return mapToResponse(savedUser);
    }

    /**
     * Get user by email or employee ID
     */
    public UserResponse getUserByEmailOrEmployeeId(String emailOrEmployeeId) {
        log.info("Fetching user by email or employee ID: {}", emailOrEmployeeId);

        User user = userRepository.findByEmail(emailOrEmployeeId)
                .orElseGet(() -> userRepository.findByEmployeeId(emailOrEmployeeId)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found with email or employee ID: " + emailOrEmployeeId)));

        return mapToResponse(user);
    }

    /**
     * Get user by ID
     */
    public UserResponse getUserById(Long id) {
        log.info("Fetching user by ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        return mapToResponse(user);
    }

    /**
     * Get user entity by ID (internal use)
     */
    public User getUserEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    /**
     * Get user entity by email (internal use)
     */
    public User getUserEntityByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    /**
     * Update user profile
     * Users can update their own profile
     * HR can update employee profiles
     */
    @Transactional
    public UserResponse updateUser(Long userId, UpdateUserRequest request, String currentUserEmail) {
        log.info("Updating user with ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        // Check if current user is updating their own profile or is HR/ADMIN
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));

        if (!currentUser.getId().equals(userId) && 
            !currentUser.hasRole(Role.HR) && 
            !currentUser.hasRole(Role.ADMIN)) {
            throw new UnauthorizedException("You can only update your own profile");
        }

        // Update fields
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("Email already exists");
            }
            user.setEmail(request.getEmail());
        }
        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        if (request.getDepartment() != null) user.setDepartment(request.getDepartment());
        if (request.getDesignation() != null) user.setDesignation(request.getDesignation());

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully with ID: {}", updatedUser.getId());
        return mapToResponse(updatedUser);
    }

    /**
     * Assign role to user
     * Only ADMIN or HR can assign roles
     * Only HR and ADMIN roles can be assigned via API
     */
    @Transactional
    public UserResponse assignRole(Long userId, AssignRoleRequest request, String currentUserEmail) {
        log.info("Assigning role {} to user ID: {}", request.getRole(), userId);

        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));

        // Only ADMIN or HR can assign roles
        if (!currentUser.hasRole(Role.ADMIN) && !currentUser.hasRole(Role.HR)) {
            throw new UnauthorizedException("Only ADMIN or HR can assign roles");
        }

        // Only HR and ADMIN roles can be assigned via API
        if (request.getRole() != Role.HR && request.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only HR and ADMIN roles can be assigned via API. Manager role is assigned automatically when user is allocated as manager to a project.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        user.addRole(request.getRole());
        User updatedUser = userRepository.save(user);

        log.info("Role {} assigned to user ID: {}", request.getRole(), userId);
        return mapToResponse(updatedUser);
    }

    /**
     * Search users with pagination
     * HR can view all employee profiles with pagination
     */
    public UserListResponse searchUsers(UserSearchRequest request) {
        log.info("Searching users with filters: {}", request);

        Pageable pageable = PageRequest.of(
                request.getPage() != null ? request.getPage() : 0,
                request.getSize() != null ? request.getSize() : 20
        );

        Page<User> userPage = userRepository.searchUsers(
                request.getSearchTerm(),
                request.getUserType(),
                request.getStatus(),
                pageable
        );

        return UserListResponse.builder()
                .users(userPage.getContent().stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList()))
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .currentPage(userPage.getNumber())
                .pageSize(userPage.getSize())
                .build();
    }

    /**
     * Upload profile picture
     */
    @Transactional
    public UserResponse uploadProfilePicture(Long userId, String profilePictureUrl) {
        log.info("Uploading profile picture for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        user.setProfilePictureUrl(profilePictureUrl);
        User updatedUser = userRepository.save(user);

        log.info("Profile picture uploaded for user ID: {}", userId);
        return mapToResponse(updatedUser);
    }

    /**
     * Validate credentials (used by auth-service)
     * Validates email and password, returns user info if valid
     */
    public UserInfoResponse validateCredentials(ValidateCredentialsRequest request) {
        log.info("Validating credentials for email: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        // Validate password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        // Return user info (without password)
        return UserInfoResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .roles(user.getRoles().stream()
                        .map(role -> role.name())
                        .collect(Collectors.toSet()))
                .status(user.getStatus().name())
                .build();
    }

    /**
     * Map User entity to UserResponse DTO
     */
    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .employeeId(user.getEmployeeId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .userType(user.getUserType())
                .status(user.getStatus())
                .roles(user.getRoles())
                .profilePictureUrl(user.getProfilePictureUrl())
                .phone(user.getPhone())
                .department(user.getDepartment())
                .designation(user.getDesignation())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}

