package com.webtrak.admin_service.controller;

import com.webtrak.admin_service.dto.request.CreateAllocationRequest;
import com.webtrak.admin_service.dto.response.AllocationResponse;
import com.webtrak.admin_service.enum_.AllocationType;
import com.webtrak.admin_service.service.AllocationService;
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
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/allocations")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Allocation Management", description = "APIs for allocation management operations")
public class AllocationController {

    private final AllocationService allocationService;

    @PostMapping
    @Operation(summary = "Create allocation", description = "Only HR can allocate employees")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<AllocationResponse> createAllocation(
            @Valid @RequestBody CreateAllocationRequest request,
            Authentication authentication) {
        String createdBy = authentication.getName();
        AllocationResponse response = allocationService.createAllocation(request, createdBy);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update allocation")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<AllocationResponse> updateAllocation(
            @PathVariable Long id,
            @Valid @RequestBody CreateAllocationRequest request,
            Authentication authentication) {
        String updatedBy = authentication.getName();
        AllocationResponse response = allocationService.updateAllocation(id, request, updatedBy);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete allocation")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<Void> deleteAllocation(@PathVariable Long id) {
        allocationService.deleteAllocation(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get allocations by user ID")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<AllocationResponse>> getAllocationsByUserId(@PathVariable Long userId) {
        List<AllocationResponse> response = allocationService.getAllocationsByUserId(userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Search allocations", description = "HR can view all allocations with filters")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<Page<AllocationResponse>> searchAllocations(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) AllocationType allocationType,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<AllocationResponse> response = allocationService.searchAllocations(
                projectId, userId, allocationType, role, searchTerm, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/expiring")
    @Operation(summary = "Get expiring allocations", description = "HR can view allocations expiring in next N days")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<List<AllocationResponse>> getExpiringAllocations(
            @RequestParam(defaultValue = "30") int days) {
        List<AllocationResponse> response = allocationService.getExpiringAllocations(days);
        return ResponseEntity.ok(response);
    }
}

