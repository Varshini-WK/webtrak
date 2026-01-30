package com.webtrak.auth_service.controller;

import com.webtrak.auth_service.dto.request.LoginRequest;
import com.webtrak.auth_service.dto.request.SignupRequest;
import com.webtrak.auth_service.dto.response.LoginResponse;
import com.webtrak.auth_service.dto.response.SignupResponse;
import com.webtrak.auth_service.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Authentication Controller
 * Handles login, logout, and token validation
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "APIs for authentication operations")
public class AuthController {

    private final AuthService authService;

    /**
     * Signup/Register endpoint
     * Creates a new user account
     */
    @PostMapping("/signup")
    @Operation(summary = "Signup", description = "Register a new user account. Returns success message.")
    public ResponseEntity<SignupResponse> signup(@Valid @RequestBody SignupRequest request) {
        log.info("Signup attempt for email: {}", request.getEmail());
        SignupResponse response = authService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Login endpoint
     * Authenticates user and returns JWT token
     */
    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticate user with email and password. Returns JWT token.")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login attempt for email: {}", request.getEmail());
        LoginResponse response = authService.login(request.getEmail(), request.getPassword());
        return ResponseEntity.ok(response);
    }

    /**
     * Logout endpoint
     * JWT is stateless, so logout is handled client-side
     * This endpoint is for consistency and can log logout events
     */
    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Logout user. JWT tokens are stateless, so client should discard the token.")
    public ResponseEntity<Map<String, String>> logout() {
        log.info("User logged out");
        Map<String, String> response = new HashMap<>();
        response.put("message", "Logged out successfully");
        response.put("note", "Please discard the JWT token on client side");
        return ResponseEntity.ok(response);
    }

    /**
     * Validate token endpoint
     * Checks if a JWT token is valid
     */
    @GetMapping("/validate")
    @Operation(summary = "Validate token", description = "Check if JWT token is valid")
    public ResponseEntity<Map<String, Object>> validateToken(
            @RequestHeader("Authorization") String authHeader) {
        boolean isValid = authService.validateToken(authHeader);
        Map<String, Object> response = new HashMap<>();
        response.put("valid", isValid);
        return ResponseEntity.ok(response);
    }
}

