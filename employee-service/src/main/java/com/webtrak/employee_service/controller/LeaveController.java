package com.webtrak.employee_service.controller;

import com.webtrak.employee_service.dto.request.ApproveLeaveRequest;
import com.webtrak.employee_service.dto.request.CreateLeaveRequest;
import com.webtrak.employee_service.dto.response.LeaveBalanceResponse;
import com.webtrak.employee_service.dto.response.LeaveRequestResponse;
import com.webtrak.employee_service.enum_.LeaveType;
import com.webtrak.employee_service.service.LeaveService;
import com.webtrak.employee_service.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Leave Management", description = "APIs for leave management operations")
public class LeaveController {

    private final LeaveService leaveService;
    private final JwtUtil jwtUtil;

    // ---------------- Create Leave Request ----------------
    @PostMapping
    @Operation(summary = "Create leave request", description = "All employees can apply for leave")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<LeaveRequestResponse> createLeaveRequest(
            @Valid @RequestBody CreateLeaveRequest request,
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserIdFromAuthHeader(authHeader);

        LeaveRequestResponse response = leaveService.createLeaveRequest(request, String.valueOf(userId));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ---------------- Approve / Reject Leave ----------------
    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve/reject leave request", description = "Managers and HR can approve/reject")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER')")
    public ResponseEntity<LeaveRequestResponse> approveLeaveRequest(
            @PathVariable Long id,
            @Valid @RequestBody ApproveLeaveRequest request,
            @RequestHeader("Authorization") String authHeader) {

        Long approverId = extractUserIdFromAuthHeader(authHeader);
        String approverType = requestApproverType(authHeader);

        LeaveRequestResponse response = leaveService.approveLeaveRequest(id, request, approverId, approverType);
        return ResponseEntity.ok(response);
    }

    // ---------------- Update Leave Request ----------------
    @PutMapping("/{id}")
    @Operation(summary = "Update leave request", description = "Employee can update own pending requests")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<LeaveRequestResponse> updateLeaveRequest(
            @PathVariable Long id,
            @Valid @RequestBody CreateLeaveRequest request,
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserIdFromAuthHeader(authHeader);

        LeaveRequestResponse response = leaveService.updateLeaveRequest(id, request, userId);
        return ResponseEntity.ok(response);
    }

    // ---------------- Delete Leave Request ----------------
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete leave request", description = "Employee can delete own pending requests, HR can delete any")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> deleteLeaveRequest(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserIdFromAuthHeader(authHeader);
        boolean isHR = requestApproverType(authHeader).equals("HR");

        leaveService.deleteLeaveRequest(id, userId, isHR);
        return ResponseEntity.noContent().build();
    }

    // ---------------- Get Leave Requests ----------------
    @GetMapping
    @Operation(summary = "Get leave requests", description = "Get own requests or all requests (HR)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Page<LeaveRequestResponse>> getLeaveRequests(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) LeaveType leaveType,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestHeader("Authorization") String authHeader) {

        if (userId == null) {
            userId = extractUserIdFromAuthHeader(authHeader);
        }

        Page<LeaveRequestResponse> response = leaveService.getLeaveRequestsByUser(
                userId, leaveType, fromDate, toDate, page, size);
        return ResponseEntity.ok(response);
    }

    // ---------------- Get Leave Balance ----------------
    @GetMapping("/balance")
    @Operation(summary = "Get leave balance")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<LeaveBalanceResponse> getLeaveBalance(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestHeader("Authorization") String authHeader) {

        if (userId == null) {
            userId = extractUserIdFromAuthHeader(authHeader);
        }

        LeaveBalanceResponse response = leaveService.getLeaveBalance(userId, year, month);
        return ResponseEntity.ok(response);
    }

    // ---------------- Award Leaves ----------------
    @PostMapping("/award")
    @Operation(summary = "Award leaves", description = "Only Admin can award leaves")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> awardLeaves(
            @RequestParam Long userId,
            @RequestParam Double days,
            @RequestParam(required = false) String description,
            @RequestHeader("Authorization") String authHeader) {

        leaveService.awardLeaves(userId, days, description != null ? description : "Admin awarded leave");
        return ResponseEntity.ok().build();
    }

    // ------------------- Helper Methods -------------------

    /**
     * Extract userId from JWT token in Authorization header
     */
    private Long extractUserIdFromAuthHeader(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return jwtUtil.getUserIdFromToken(token);
    }

    /**
     * Determine approver type (HR or MANAGER) from JWT roles
     */
    private String requestApproverType(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        List<String> roles = jwtUtil.getRolesFromToken(token);
        if (roles.contains("ROLE_HR")) return "HR";
        else return "MANAGER";
    }
}
