package com.webtrak.employee_service.service;
//import com.webtrak.employee_service.repository;
import com.webtrak.employee_service.dto.request.ApproveLeaveRequest;
import com.webtrak.employee_service.dto.request.CreateLeaveRequest;
import com.webtrak.employee_service.dto.response.LeaveBalanceResponse;
import com.webtrak.employee_service.dto.response.LeaveRequestResponse;
import com.webtrak.employee_service.entity.LeaveApproval;
import com.webtrak.employee_service.entity.LeaveBalance;
import com.webtrak.employee_service.entity.LeaveRequest;
import com.webtrak.employee_service.entity.LeaveTransaction;
import com.webtrak.employee_service.enum_.LeaveType;
import com.webtrak.employee_service.enum_.RequestStatus;
import com.webtrak.employee_service.exception.ResourceNotFoundException;
import com.webtrak.employee_service.exception.UnauthorizedException;
import com.webtrak.employee_service.repository.*;
import com.webtrak.employee_service.util.KafkaProducerUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Leave Service
 * Handles leave requests, approvals, and balance management
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LeaveService {


    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveTransactionRepository leaveTransactionRepository;
    private final LeaveApprovalRepository leaveApprovalRepository;
    private final KafkaProducerUtil kafkaProducerUtil;

    /**
     * Create leave request
     * All employees can apply for leave
     */
    @Transactional
    public LeaveRequestResponse createLeaveRequest(CreateLeaveRequest request, String email) {
        log.info("Creating leave request for user email: {}", email);

        // TEMP mapping (until user-service integration)
        Long userId = email.hashCode() & 0xfffffffL;
        // Validate dates
        if (request.getToDate().isBefore(request.getFromDate())) {
            throw new IllegalArgumentException("End date must be after start date");
        }

        // Half-day leave allowed only for single day
        if (request.getIsHalfDay() && !request.getFromDate().equals(request.getToDate())) {
            throw new IllegalArgumentException("Half-day leave allowed only for single day");
        }

        // Check for overlapping pending/approved requests
        List<LeaveRequest> overlapping = leaveRequestRepository.findOverlappingRequests(
                userId,
                request.getFromDate(),
                request.getToDate(),
                Arrays.asList(RequestStatus.PENDING, RequestStatus.APPROVED)
        );

        if (!overlapping.isEmpty()) {
            throw new IllegalArgumentException("Cannot apply if another pending/approved leave exists for same period");
        }

        // Validate leave balance (can borrow up to -3 days)
        double leaveDays = calculateLeaveDays(request.getFromDate(), request.getToDate(), request.getIsHalfDay());
        double currentBalance = getCurrentLeaveBalance(userId);
        if (currentBalance - leaveDays < -3.0) {
            throw new IllegalArgumentException("Leave balance insufficient. Can borrow up to -3 days maximum.");
        }

        // WFH not allowed if employee is on bench (unless HR) - This would require allocation-service integration
        // For now, basic validation

        // Create leave request
        LeaveRequest leaveRequest = LeaveRequest.builder()
                .userId(userId)
                .leaveType(request.getLeaveType())
                .fromDate(request.getFromDate())
                .toDate(request.getToDate())
                .isHalfDay(request.getIsHalfDay())
                .comments(request.getComments())
                .referenceFileUrl(request.getReferenceFileUrl())
                .status(RequestStatus.PENDING)
                .build();

        LeaveRequest savedRequest = leaveRequestRepository.save(leaveRequest);

        // Publish event to notify managers and HR
        kafkaProducerUtil.sendMessage("leave.requested",
                savedRequest.getId().toString(),
                "Leave request created: " + savedRequest.getId());

        log.info("Leave request created successfully with ID: {}", savedRequest.getId());
        return mapToResponse(savedRequest);
    }

    /**
     * Approve/reject leave request
     * Two-level approval: Manager → HR (final)
     */
    @Transactional
    public LeaveRequestResponse approveLeaveRequest(Long requestId, ApproveLeaveRequest request, Long approverId, String approverType) {
        log.info("Processing leave approval for request ID: {} by {} {}", requestId, approverType, approverId);

        LeaveRequest leaveRequest = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with ID: " + requestId));

        // Self-approval not allowed
        if (leaveRequest.getUserId().equals(approverId)) {
            throw new UnauthorizedException("Self-approval not allowed");
        }

        // Check if already approved/rejected by same person
        LeaveApproval existingApproval = leaveApprovalRepository
                .findByRequestIdAndApprover(requestId, approverId, approverType)
                .orElse(null);

        if (existingApproval != null) {
            throw new IllegalArgumentException("Cannot approve/reject same request twice by same person");
        }

        // If HR rejects, no one else can approve (except HR can change it)
        if (leaveRequest.getStatus() == RequestStatus.REJECTED && !approverType.equals("HR")) {
            throw new UnauthorizedException("Request already rejected by HR. Only HR can change it.");
        }

        // Create approval record
        LeaveApproval approval = LeaveApproval.builder()
                .requestId(requestId)
                .approverId(approverId)
                .approverType(approverType)
                .projectId(request.getProjectId())
                .isApproved(request.getIsApproved())
                .rejectionMessage(request.getIsApproved() ? null : request.getRejectionMessage())
                .build();

        leaveApprovalRepository.save(approval);

        // HR has final authority
        if (approverType.equals("HR")) {
            if (request.getIsApproved()) {
                leaveRequest.setStatus(RequestStatus.APPROVED);
                // Deduct leave from balance
                deductLeaveBalance(leaveRequest);
            } else {
                leaveRequest.setStatus(RequestStatus.REJECTED);
                if (request.getRejectionMessage() == null || request.getRejectionMessage().isEmpty()) {
                    throw new IllegalArgumentException("Rejection requires a message");
                }
            }
        } else if (approverType.equals("MANAGER")) {
            // Manager approval - check if all managers approved (one per project is sufficient)
            // For now, keep status as PENDING until HR approves
        }

        LeaveRequest updatedRequest = leaveRequestRepository.save(leaveRequest);

        // Publish event
        kafkaProducerUtil.sendMessage("leave.approved",
                updatedRequest.getId().toString(),
                "Leave request " + (request.getIsApproved() ? "approved" : "rejected") + " by " + approverType);

        return mapToResponse(updatedRequest);
    }

    /**
     * Update leave request
     * Employee can update only own pending requests
     */
    @Transactional
    public LeaveRequestResponse updateLeaveRequest(Long requestId, CreateLeaveRequest request, Long userId) {
        log.info("Updating leave request ID: {}", requestId);

        LeaveRequest leaveRequest = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with ID: " + requestId));

        // Can update only own pending requests
        if (!leaveRequest.getUserId().equals(userId)) {
            throw new UnauthorizedException("You can only update your own requests");
        }

        if (leaveRequest.getStatus() != RequestStatus.PENDING) {
            throw new IllegalArgumentException("Can update only pending requests");
        }

        // Update fields
        leaveRequest.setFromDate(request.getFromDate());
        leaveRequest.setToDate(request.getToDate());
        leaveRequest.setIsHalfDay(request.getIsHalfDay());
        leaveRequest.setComments(request.getComments());
        leaveRequest.setReferenceFileUrl(request.getReferenceFileUrl());

        LeaveRequest updatedRequest = leaveRequestRepository.save(leaveRequest);
        return mapToResponse(updatedRequest);
    }

    /**
     * Delete leave request
     * Employee can delete own pending requests, HR can delete any
     */
    @Transactional
    public void deleteLeaveRequest(Long requestId, Long userId, boolean isHR) {
        log.info("Deleting leave request ID: {}", requestId);

        LeaveRequest leaveRequest = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with ID: " + requestId));

        if (!isHR && !leaveRequest.getUserId().equals(userId)) {
            throw new UnauthorizedException("You can only delete your own requests");
        }

        if (!isHR && leaveRequest.getStatus() != RequestStatus.PENDING) {
            throw new IllegalArgumentException("Can delete only pending requests");
        }

        leaveRequestRepository.delete(leaveRequest);
    }

    /**
     * Get leave requests by user
     */
    public Page<LeaveRequestResponse> getLeaveRequestsByUser(Long userId, LeaveType leaveType,
                                                              LocalDate fromDate, LocalDate toDate,
                                                              int page, int size) {
        log.info("Fetching leave requests for user ID: {}", userId);
        Pageable pageable = PageRequest.of(page, size);
        Page<LeaveRequest> requests = leaveRequestRepository.searchLeaveRequests(
                userId, leaveType, null, fromDate, toDate, pageable);
        return requests.map(this::mapToResponse);
    }

    /**
     * Get leave balance
     */
    public LeaveBalanceResponse getLeaveBalance(Long userId, Integer year, Integer month) {
        log.info("Fetching leave balance for user ID: {}, year: {}, month: {}", userId, year, month);

        if (year == null) year = LocalDate.now().getYear();
        if (month == null) month = LocalDate.now().getMonthValue();

        Integer finalYear = year;
        Integer finalMonth = month;
        LeaveBalance balance = leaveBalanceRepository
                .findByUserIdAndYearAndMonth(userId, year, month)
                .orElseGet(() -> createDefaultBalance(userId, finalYear, finalMonth));

        double totalBalance = balance.getPrimaryLeave() + balance.getSecondaryLeave() + balance.getCarryForward();

        return LeaveBalanceResponse.builder()
                .userId(balance.getUserId())
                .year(balance.getYear())
                .month(balance.getMonth())
                .primaryLeave(balance.getPrimaryLeave())
                .secondaryLeave(balance.getSecondaryLeave())
                .carryForward(balance.getCarryForward())
                .totalBalance(totalBalance)
                .build();
    }

    /**
     * Award leaves (Admin only)
     * Awarded leaves go to secondary leave balance
     */
    @Transactional
    public void awardLeaves(Long userId, Double days, String description) {
        log.info("Awarding {} days leave to user ID: {}", days, userId);

        LocalDate now = LocalDate.now();
        LeaveBalance balance = leaveBalanceRepository
                .findByUserIdAndYearAndMonth(userId, now.getYear(), now.getMonthValue())
                .orElseGet(() -> createDefaultBalance(userId, now.getYear(), now.getMonthValue()));

        balance.setSecondaryLeave(balance.getSecondaryLeave() + days);
        leaveBalanceRepository.save(balance);

        // Create transaction
        LeaveTransaction transaction = LeaveTransaction.builder()
                .userId(userId)
                .transactionType("AWARD")
                .secondaryLeaveChange(days)
                .description(description)
                .build();
        leaveTransactionRepository.save(transaction);
    }

    /**
     * Calculate leave days (excluding weekends)
     */
    private double calculateLeaveDays(LocalDate fromDate, LocalDate toDate, Boolean isHalfDay) {
        if (isHalfDay) {
            return 0.5;
        }

        long days = 0;
        LocalDate current = fromDate;
        while (!current.isAfter(toDate)) {
            if (current.getDayOfWeek() != DayOfWeek.SATURDAY && current.getDayOfWeek() != DayOfWeek.SUNDAY) {
                days++;
            }
            current = current.plusDays(1);
        }
        return days;
    }

    /**
     * Get current leave balance
     */
    private double getCurrentLeaveBalance(Long userId) {
        LocalDate now = LocalDate.now();
        LeaveBalance balance = leaveBalanceRepository
                .findByUserIdAndYearAndMonth(userId, now.getYear(), now.getMonthValue())
                .orElseGet(() -> createDefaultBalance(userId, now.getYear(), now.getMonthValue()));

        return balance.getPrimaryLeave() + balance.getSecondaryLeave() + balance.getCarryForward();
    }

    /**
     * Deduct leave from balance
     * Primary leave deducted first, then secondary
     */
    @Transactional
    private void deductLeaveBalance(LeaveRequest leaveRequest) {
        double leaveDays = calculateLeaveDays(leaveRequest.getFromDate(), leaveRequest.getToDate(), leaveRequest.getIsHalfDay());

        LocalDate now = LocalDate.now();
        LeaveBalance balance = leaveBalanceRepository
                .findByUserIdAndYearAndMonth(leaveRequest.getUserId(), now.getYear(), now.getMonthValue())
                .orElseGet(() -> createDefaultBalance(leaveRequest.getUserId(), now.getYear(), now.getMonthValue()));

        double primaryDeduction = Math.min(leaveDays, balance.getPrimaryLeave());
        double secondaryDeduction = leaveDays - primaryDeduction;

        balance.setPrimaryLeave(balance.getPrimaryLeave() - primaryDeduction);
        balance.setSecondaryLeave(balance.getSecondaryLeave() - secondaryDeduction);
        leaveBalanceRepository.save(balance);

        // Create transaction
        LeaveTransaction transaction = LeaveTransaction.builder()
                .userId(leaveRequest.getUserId())
                .requestId(leaveRequest.getId())
                .transactionType("DEDUCTION")
                .primaryLeaveChange(-primaryDeduction)
                .secondaryLeaveChange(-secondaryDeduction)
                .description("Leave deduction for request: " + leaveRequest.getId())
                .build();
        leaveTransactionRepository.save(transaction);
    }

    /**
     * Create default balance
     */
    private LeaveBalance createDefaultBalance(Long userId, Integer year, Integer month) {
        LeaveBalance balance = LeaveBalance.builder()
                .userId(userId)
                .year(year)
                .month(month)
                .primaryLeave(0.0)
                .secondaryLeave(0.0)
                .carryForward(0.0)
                .build();
        return leaveBalanceRepository.save(balance);
    }

    private LeaveRequestResponse mapToResponse(LeaveRequest request) {
        return LeaveRequestResponse.builder()
                .id(request.getId())
                .userId(request.getUserId())
                .leaveType(request.getLeaveType())
                .fromDate(request.getFromDate())
                .toDate(request.getToDate())
                .isHalfDay(request.getIsHalfDay())
                .comments(request.getComments())
                .status(request.getStatus())
                .referenceFileUrl(request.getReferenceFileUrl())
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
    }
}

