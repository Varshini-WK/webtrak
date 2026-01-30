package com.webtrak.auth_service.service;

import com.webtrak.auth_service.dto.request.CreateUserRequest;
import com.webtrak.auth_service.dto.request.LoginRequest;
import com.webtrak.auth_service.dto.request.SignupRequest;
import com.webtrak.auth_service.dto.request.ValidateCredentialsRequest;
import com.webtrak.auth_service.dto.response.LoginResponse;
import com.webtrak.auth_service.dto.response.SignupResponse;
import com.webtrak.auth_service.dto.response.UserInfoResponse;
import com.webtrak.auth_service.exception.UnauthorizedException;
import com.webtrak.auth_service.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Authentication Service
 * Handles user authentication and JWT token generation
 * Communicates with user-service to validate credentials
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final JwtUtil jwtUtil;
    private final RestTemplate restTemplate;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    @Value("${user-service.url}")
    private String userServiceUrl;

    /**
     * Login user
     * Validates credentials with user-service and returns JWT token
     */
    public LoginResponse login(String email, String password) {
        log.info("Authenticating user with email: {}", email);

        // Validate credentials with user-service
        UserInfoResponse userInfo = validateCredentialsWithUserService(email, password);

        // Check if user is active
        if (!"ACTIVE".equalsIgnoreCase(userInfo.getStatus())) {
            throw new UnauthorizedException("User account is inactive");
        }

        // Generate JWT token
        String roles = userInfo.getRoles().stream()
                .collect(Collectors.joining(","));

        String token = jwtUtil.generateToken(email, roles);

        log.info("User {} logged in successfully", email);

        return LoginResponse.builder()
                .token(token)
                .email(userInfo.getEmail())
                .userId(userInfo.getId())
                .roles(userInfo.getRoles())
                .tokenType("Bearer")
                .expiresIn(jwtExpiration)
                .build();
    }

    /**
     * Validate credentials with user-service
     * In a microservices architecture, auth-service calls user-service
     */
    private UserInfoResponse validateCredentialsWithUserService(String email, String password) {
        try {
            ValidateCredentialsRequest request = new ValidateCredentialsRequest();
            request.setEmail(email);
            request.setPassword(password);

            ResponseEntity<UserInfoResponse> response = restTemplate.postForEntity(
                    userServiceUrl + "/api/users/validate-credentials",
                    request,
                    UserInfoResponse.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return response.getBody();
            } else {
                throw new UnauthorizedException("Invalid email or password");
            }
        } catch (Exception e) {
            log.error("Error validating credentials with user-service: {}", e.getMessage());
            throw new UnauthorizedException("Invalid email or password");
        }
    }

    /**
     * Signup/Register new user
     * Creates user in user-service and returns success response
     */
    public SignupResponse signup(SignupRequest request) {
        log.info("Signing up new user with email: {}", request.getEmail());

        // Create user request for user-service
        // Map SignupRequest to user-service CreateUserRequest format
        Map<String, Object> createUserRequest = new HashMap<>();
        createUserRequest.put("employeeId", request.getEmployeeId());
        createUserRequest.put("email", request.getEmail());
        createUserRequest.put("password", request.getPassword());
        createUserRequest.put("firstName", request.getFirstName());
        createUserRequest.put("lastName", request.getLastName());
        createUserRequest.put("userType", request.getUserType() != null ? request.getUserType().name() : "EMPLOYEE");
        createUserRequest.put("phone", request.getPhone());
        createUserRequest.put("department", request.getDepartment());
        createUserRequest.put("designation", request.getDesignation());

        try {
            // Call user-service to create user
            // Note: We're using a public endpoint, so we need to add a public signup endpoint to user-service
            // For now, we'll use the existing create endpoint with a special header or create a new public endpoint
            // Use Map for request body to match user-service format
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    userServiceUrl + "/api/users/public/signup",
                    createUserRequest,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.CREATED || response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> userResponse = response.getBody();
                Long userId = userResponse != null && userResponse.get("id") != null 
                    ? Long.valueOf(userResponse.get("id").toString()) 
                    : null;
                log.info("User signed up successfully with ID: {}", userId);
                
                return SignupResponse.builder()
                        .message("User registered successfully")
                        .userId(userId)
                        .email(request.getEmail())
                        .note("Please login to continue")
                        .build();
            } else {
                throw new IllegalArgumentException("Failed to create user");
            }
        } catch (Exception e) {
            log.error("Error creating user in user-service: {}", e.getMessage());
            // Extract error message if available
            String errorMessage = e.getMessage();
            if (errorMessage != null && errorMessage.contains("already exists")) {
                throw new IllegalArgumentException("User with this email or employee ID already exists");
            }
            throw new IllegalArgumentException("Failed to register user: " + errorMessage);
        }
    }

    /**
     * Validate JWT token
     */
    public boolean validateToken(String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return false;
            }

            String token = authHeader.substring(7);
            String email = jwtUtil.getEmailFromToken(token);
            return jwtUtil.validateToken(token, email);
        } catch (Exception e) {
            log.error("Token validation failed: {}", e.getMessage());
            return false;
        }
    }
}

