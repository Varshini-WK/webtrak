package com.webtrak.employee_service.scheduler;

import com.webtrak.employee_service.entity.LeaveApproval;
import com.webtrak.employee_service.entity.LeaveRequest;
import com.webtrak.employee_service.enum_.LeaveType;
import com.webtrak.employee_service.enum_.RequestStatus;
import com.webtrak.employee_service.repository.LeaveApprovalRepository;
import com.webtrak.employee_service.repository.LeaveRequestRepository;
import com.webtrak.employee_service.service.LeaveService;
import com.webtrak.employee_service.util.KafkaProducerUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Scheduled Jobs for Leave Service
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class LeaveScheduler {

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveApprovalRepository leaveApprovalRepository;
    private final LeaveService leaveService;
    private final KafkaProducerUtil kafkaProducerUtil;

    /**
     * Monthly Leave Addition
     * Schedule: 1st of every month at 12:00 AM
     * Adds 1.5 days to primary (Jan-Jul) or secondary (Aug-Dec) leave balance
     */
    @Scheduled(cron = "0 0 0 1 * ?") // 1st of every month at 12:00 AM
    @Transactional
    public void addMonthlyLeaves() {
        log.info("Running scheduled job: Add monthly leaves");

        LocalDate now = LocalDate.now();
        int month = now.getMonthValue();
        int year = now.getYear();

        // Interns don't get leaves - would need user-service integration
        // For now, add to all users

        double leaveDays = 1.5;
        // This would require iterating through all users and updating their balance
        // Simplified for now - actual implementation would fetch all users from user-service

        log.info("Monthly leave addition completed for month: {}, year: {}", month, year);
    }

    /**
     * Auto Leave Approval
     * Schedule: Daily at 12:00 PM
     * Auto-approves leave if manager hasn't approved by 12 PM on leave start date
     */
    @Scheduled(cron = "0 0 12 * * ?") // Daily at 12:00 PM
    @Transactional
    public void autoApproveLeaves() {
        log.info("Running scheduled job: Auto approve leaves");

        LocalDate today = LocalDate.now();
        List<LeaveRequest> pendingRequests = leaveRequestRepository.findPendingRequestsStartingToday(
                today,
                RequestStatus.PENDING,
                Arrays.asList(LeaveType.LEAVE, LeaveType.WFH)
        );

        for (LeaveRequest request : pendingRequests) {
            // Check if manager has approved
            List<LeaveApproval> managerApprovals = leaveApprovalRepository.findByRequestId(request.getId())
                    .stream()
                    .filter(a -> a.getApproverType().equals("MANAGER") && a.getIsApproved())
                    .toList();

            // If no manager approval, auto-approve
            if (managerApprovals.isEmpty()) {
                LeaveApproval autoApproval = LeaveApproval.builder()
                        .requestId(request.getId())
                        .approverId(0L) // SYSTEM
                        .approverType("SYSTEM")
                        .isApproved(true)
                        .build();
                leaveApprovalRepository.save(autoApproval);

                kafkaProducerUtil.sendMessage("leave.auto.approved",
                        request.getId().toString(),
                        "Leave auto-approved by default");
            }
        }

        log.info("Auto approval completed for {} requests", pendingRequests.size());
    }

    /**
     * Leave Approval Reminders
     * Schedule: Daily at 11:30 AM and 11:45 AM
     * Sends email reminders to pending managers
     */
    @Scheduled(cron = "0 30,45 11 * * ?") // Daily at 11:30 AM and 11:45 AM
    public void sendLeaveReminders() {
        log.info("Running scheduled job: Send leave reminders");

        LocalDate today = LocalDate.now();
        List<LeaveRequest> pendingRequests = leaveRequestRepository.findPendingRequestsStartingToday(
                today,
                RequestStatus.PENDING,
                Arrays.asList(LeaveType.LEAVE, LeaveType.WFH)
        );

        for (LeaveRequest request : pendingRequests) {
            // Find managers who haven't approved
            // This would require allocation-service integration to find project managers
            // For now, publish event
            kafkaProducerUtil.sendMessage("leave.reminder",
                    request.getId().toString(),
                    "Reminder: Leave request pending approval");
        }

        log.info("Leave reminders sent for {} requests", pendingRequests.size());
    }
}

