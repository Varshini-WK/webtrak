package com.webtrak.admin_service.service;

import com.webtrak.admin_service.dto.request.CreateAllocationRequest;
import com.webtrak.admin_service.dto.response.AllocationResponse;
import com.webtrak.admin_service.entity.Allocation;
import com.webtrak.admin_service.enum_.AllocationType;
import com.webtrak.admin_service.exception.ResourceNotFoundException;
import com.webtrak.admin_service.entity.User;
import com.webtrak.admin_service.entity.Project;
import com.webtrak.admin_service.repository.AllocationRepository;
import com.webtrak.admin_service.repository.UserRepository;
import com.webtrak.admin_service.repository.ProjectRepository;
import com.webtrak.admin_service.util.KafkaProducerUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Allocation Service
 * Handles employee allocation to projects with BENCH auto-allocation logic
 * REFACTORED: Uses JPA relationships (User and Project entities)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AllocationService {

    private final AllocationRepository allocationRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final KafkaProducerUtil kafkaProducerUtil;

    /**
     * Create allocation
     * Only HR can allocate employees
     * Automatically creates/updates BENCH allocation
     */
    @Transactional
    public AllocationResponse createAllocation(CreateAllocationRequest request, String createdBy) {
        log.info("Creating allocation for user ID: {} to project ID: {}", request.getUserId(), request.getProjectId());

        // Validate dates
        if (request.getEndDate() != null && request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException("End date must be after start date");
        }

        // Validate allocation type rules
        validateAllocationTypeRules(request);

        // Check for overlapping active allocations
        List<Allocation> overlapping = allocationRepository.findOverlappingAllocations(
                request.getUserId(),
                request.getProjectId(),
                request.getStartDate(),
                request.getEndDate() != null ? request.getEndDate() : LocalDate.now().plusYears(10)
        );

        if (!overlapping.isEmpty()) {
            throw new IllegalArgumentException("Cannot have duplicate active allocation for same user-project combination");
        }

        // Validate max 8 hours per day
        if (request.getHoursPerDay() > 8.0) {
            throw new IllegalArgumentException("Maximum 8 hours per day allocation allowed");
        }

        // REFACTORED: Fetch User and Project entities
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + request.getUserId()));
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + request.getProjectId()));

        // Create allocation with JPA relationships
        Allocation allocation = Allocation.builder()
                .user(user)
                .project(project)
                .allocationType(request.getAllocationType())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .hoursPerDay(request.getHoursPerDay())
                .allocationRole(request.getAllocationRole())
                .isManager(request.getIsManager() != null ? request.getIsManager() : false)
                .isActive(true)
                .lockedInDate(request.getLockedInDate())
                .createdBy(createdBy)
                .build();

        Allocation savedAllocation = allocationRepository.save(allocation);

        // If marked as manager, publish event to assign MANAGER role
        if (savedAllocation.getIsManager()) {
            kafkaProducerUtil.sendMessage("allocation.manager.assigned",
                    savedAllocation.getUser().getId().toString(),
                    "Manager role assigned for project: " + savedAllocation.getProject().getId());
        }

        // Automatically create/update BENCH allocation
        updateBenchAllocation(savedAllocation.getUser().getId());

        kafkaProducerUtil.sendMessage("allocation.created",
                savedAllocation.getId().toString(),
                "Allocation created for user: " + savedAllocation.getUser().getId());

        log.info("Allocation created successfully with ID: {}", savedAllocation.getId());
        return mapToResponse(savedAllocation);
    }

    /**
     * Update allocation
     * Creates new allocation and deactivates old one
     */
    @Transactional
    public AllocationResponse updateAllocation(Long allocationId, CreateAllocationRequest request, String updatedBy) {
        log.info("Updating allocation ID: {}", allocationId);

        Allocation existingAllocation = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException("Allocation not found with ID: " + allocationId));

        // Cannot update locked allocation before locked-in date
        if (existingAllocation.getAllocationType() == AllocationType.LOCKED &&
                existingAllocation.getLockedInDate() != null &&
                LocalDate.now().isBefore(existingAllocation.getLockedInDate())) {
            throw new IllegalArgumentException("Cannot update locked allocation before locked-in date");
        }

        // Deactivate old allocation
        existingAllocation.setIsActive(false);
        allocationRepository.save(existingAllocation);

        // Create new allocation with start date as today
        CreateAllocationRequest newRequest = new CreateAllocationRequest();
        newRequest.setUserId(existingAllocation.getUser().getId());
        newRequest.setProjectId(request.getProjectId() != null ? request.getProjectId() : existingAllocation.getProject().getId());
        newRequest.setAllocationType(request.getAllocationType() != null ? request.getAllocationType() : existingAllocation.getAllocationType());
        newRequest.setStartDate(LocalDate.now());
        newRequest.setEndDate(request.getEndDate());
        newRequest.setHoursPerDay(request.getHoursPerDay() != null ? request.getHoursPerDay() : existingAllocation.getHoursPerDay());
        newRequest.setAllocationRole(request.getAllocationRole() != null ? request.getAllocationRole() : existingAllocation.getAllocationRole());
        newRequest.setIsManager(request.getIsManager() != null ? request.getIsManager() : existingAllocation.getIsManager());

        return createAllocation(newRequest, updatedBy);
    }

    /**
     * Delete allocation
     */
    @Transactional
    public void deleteAllocation(Long allocationId) {
        log.info("Deleting allocation ID: {}", allocationId);

        Allocation allocation = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException("Allocation not found with ID: " + allocationId));

        // Cannot delete locked allocation before locked-in date
        if (allocation.getAllocationType() == AllocationType.LOCKED &&
                allocation.getLockedInDate() != null &&
                LocalDate.now().isBefore(allocation.getLockedInDate())) {
            throw new IllegalArgumentException("Cannot delete locked allocation before locked-in date");
        }

        // If role was PM/DM/AM and allocation deleted, unassign manager role
        if (allocation.getIsManager() && (allocation.getAllocationRole() != null &&
                (allocation.getAllocationRole().equals("PM") || allocation.getAllocationRole().equals("DM") ||
                        allocation.getAllocationRole().equals("AM")))) {
            kafkaProducerUtil.sendMessage("allocation.manager.unassigned",
                    allocation.getUser().getId().toString(),
                    "Manager role unassigned for project: " + allocation.getProject().getId());
        }

        allocationRepository.delete(allocation);

        // Update BENCH allocation
        updateBenchAllocation(allocation.getUser().getId());
    }

    /**
     * Get allocations by user ID
     */
    public List<AllocationResponse> getAllocationsByUserId(Long userId) {
        log.info("Fetching allocations for user ID: {}", userId);
        List<Allocation> allocations = allocationRepository.findByUser_IdAndIsActive(userId, true);
        return allocations.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Search allocations with filters
     */
    public Page<AllocationResponse> searchAllocations(Long projectId, Long userId,
                                                       AllocationType allocationType, String role,
                                                       String searchTerm, int page, int size) {
        log.info("Searching allocations with filters");
        Pageable pageable = PageRequest.of(page, size);
        Page<Allocation> allocations = allocationRepository.searchAllocations(
                projectId, userId, allocationType, role, searchTerm, pageable);
        return allocations.map(this::mapToResponse);
    }

    /**
     * Get allocations expiring in next N days
     */
    public List<AllocationResponse> getExpiringAllocations(int days) {
        log.info("Fetching allocations expiring in next {} days", days);
        LocalDate targetDate = LocalDate.now().plusDays(days);
        List<Allocation> allocations = allocationRepository.findExpiredAllocations(targetDate);
        return allocations.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Automatically create/update BENCH allocation
     * Ensures employee always has allocation (either project or BENCH)
     */
    @Transactional
    public void updateBenchAllocation(Long userId) {
        log.info("Updating BENCH allocation for user ID: {}", userId);

        // Get all active non-BENCH allocations for user
        List<Allocation> activeAllocations = allocationRepository.findByUser_IdAndIsActive(userId, true)
                .stream()
                .filter(a -> a.getAllocationType() != AllocationType.BENCH)
                .collect(Collectors.toList());

        // Calculate total allocated hours per day
        double totalAllocatedHours = activeAllocations.stream()
                .mapToDouble(Allocation::getHoursPerDay)
                .sum();

        // Calculate BENCH hours (8 - total allocated)
        double benchHours = Math.max(0, 8.0 - totalAllocatedHours);

        // Find existing BENCH allocation (BENCH has null project)
        // Note: BENCH allocations have project = null, so we need to find by user and type
        List<Allocation> benchAllocations = allocationRepository.findByUser_IdAndIsActive(userId, true)
                .stream()
                .filter(a -> a.getAllocationType() == AllocationType.BENCH)
                .collect(Collectors.toList());
        Optional<Allocation> existingBench = benchAllocations.isEmpty() ? Optional.empty() : Optional.of(benchAllocations.get(0));

        if (benchHours > 0) {
            // Create or update BENCH allocation
            if (existingBench.isPresent()) {
                Allocation bench = existingBench.get();
                bench.setHoursPerDay(benchHours);
                bench.setStartDate(LocalDate.now());
                allocationRepository.save(bench);
            } else {
                // REFACTORED: Create new BENCH allocation (project is null for BENCH)
                User user = userRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
                Allocation bench = Allocation.builder()
                        .user(user)
                        .project(null) // BENCH has no project
                        .allocationType(AllocationType.BENCH)
                        .startDate(LocalDate.now())
                        .hoursPerDay(benchHours)
                        .isActive(true)
                        .createdBy("SYSTEM")
                        .build();
                allocationRepository.save(bench);
            }
        } else if (existingBench.isPresent()) {
            // Deactivate BENCH if fully allocated
            Allocation bench = existingBench.get();
            bench.setIsActive(false);
            allocationRepository.save(bench);
        }
    }

    /**
     * Validate allocation type rules
     */
    private void validateAllocationTypeRules(CreateAllocationRequest request) {
        // STAFFING allocation type only for STAFFING projects
        // STAFFING projects can only have STAFFING or LOCKED allocations
        // This validation would require project-service integration
        // For now, basic validation
        if (request.getAllocationType() == AllocationType.STAFFING) {
            // In production, validate project type is STAFFING
        }
    }

    private AllocationResponse mapToResponse(Allocation allocation) {
        return AllocationResponse.builder()
                .id(allocation.getId())
                .userId(allocation.getUser().getId())
                .projectId(allocation.getProject() != null ? allocation.getProject().getId() : null)
                .allocationType(allocation.getAllocationType())
                .startDate(allocation.getStartDate())
                .endDate(allocation.getEndDate())
                .hoursPerDay(allocation.getHoursPerDay())
                .allocationRole(allocation.getAllocationRole())
                .isManager(allocation.getIsManager())
                .isActive(allocation.getIsActive())
                .lockedInDate(allocation.getLockedInDate())
                .createdAt(allocation.getCreatedAt())
                .updatedAt(allocation.getUpdatedAt())
                .build();
    }
}

