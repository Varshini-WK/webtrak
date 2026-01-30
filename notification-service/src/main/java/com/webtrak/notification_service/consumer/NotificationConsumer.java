package com.webtrak.notification_service.consumer;

import com.webtrak.notification_service.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka Consumer for Notifications
 * Consumes messages from various Kafka topics and sends email notifications
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final EmailService emailService;

    /**
     * Consume user.created events
     */
    @KafkaListener(topics = "user.created", groupId = "notification-service-group")
    public void consumeUserCreated(String message) {
        log.info("Received user.created event: {}", message);
        // Parse message and send welcome email
        // For now, log the event
        // In production, parse JSON and extract user email
    }

    /**
     * Consume leave.requested events
     */
    @KafkaListener(topics = "leave.requested", groupId = "notification-service-group")
    public void consumeLeaveRequested(String message) {
        log.info("Received leave.requested event: {}", message);
        // Send email notification to managers and HR
        // Parse message to get leave request details
        // emailService.sendEmail(managerEmail, "Leave Request", "New leave request...");
    }

    /**
     * Consume leave.approved events
     */
    @KafkaListener(topics = "leave.approved", groupId = "notification-service-group")
    public void consumeLeaveApproved(String message) {
        log.info("Received leave.approved event: {}", message);
        // Send email notification to employee
        // Parse message to get employee email and approval status
    }

    /**
     * Consume leave.auto.approved events
     */
    @KafkaListener(topics = "leave.auto.approved", groupId = "notification-service-group")
    public void consumeLeaveAutoApproved(String message) {
        log.info("Received leave.auto.approved event: {}", message);
        // Send email notification about auto-approval
    }

    /**
     * Consume leave.reminder events
     */
    @KafkaListener(topics = "leave.reminder", groupId = "notification-service-group")
    public void consumeLeaveReminder(String message) {
        log.info("Received leave.reminder event: {}", message);
        // Send email reminder to managers for pending approvals
    }

    /**
     * Consume timelog.submitted events
     */
    @KafkaListener(topics = "timelog.submitted", groupId = "notification-service-group")
    public void consumeTimeLogSubmitted(String message) {
        log.info("Received timelog.submitted event: {}", message);
        // Send email notification to manager
    }

    /**
     * Consume timelog.approved events
     */
    @KafkaListener(topics = "timelog.approved", groupId = "notification-service-group")
    public void consumeTimeLogApproved(String message) {
        log.info("Received timelog.approved event: {}", message);
        // Send email notification to employee
    }

    /**
     * Consume timelog.default.notification events
     */
    @KafkaListener(topics = "timelog.default.notification", groupId = "notification-service-group")
    public void consumeTimeLogDefaultNotification(String message) {
        log.info("Received timelog.default.notification event: {}", message);
        // Send email to employees who haven't logged enough hours
        // Send to employee and manager
    }

    /**
     * Consume allocation.created events
     */
    @KafkaListener(topics = "allocation.created", groupId = "notification-service-group")
    public void consumeAllocationCreated(String message) {
        log.info("Received allocation.created event: {}", message);
        // Send email notification about new allocation
    }

    /**
     * Consume allocation.manager.assigned events
     */
    @KafkaListener(topics = "allocation.manager.assigned", groupId = "notification-service-group")
    public void consumeManagerAssigned(String message) {
        log.info("Received allocation.manager.assigned event: {}", message);
        // Send email notification about manager role assignment
    }

    /**
     * Consume project.created events
     */
    @KafkaListener(topics = "project.created", groupId = "notification-service-group")
    public void consumeProjectCreated(String message) {
        log.info("Received project.created event: {}", message);
        // Send email notification about new project
    }
}

