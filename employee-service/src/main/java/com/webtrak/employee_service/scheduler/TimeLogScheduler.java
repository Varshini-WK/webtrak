package com.webtrak.employee_service.scheduler;

import com.webtrak.employee_service.util.KafkaProducerUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduled Jobs for Time Log Service
 * Every 3 days at 12:00 AM - Sends email to employees who haven't logged enough hours
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TimeLogScheduler {

    private final KafkaProducerUtil kafkaProducerUtil;

    @Scheduled(cron = "0 0 0 */3 * ?") // Every 3 days at 12:00 AM
    public void sendTimeLogDefaultNotifications() {
        log.info("Running scheduled job: Send time log default notifications");

        // Checks last 3 working days
        // Only for IN_HOUSE projects
        // Sends to employee and manager
        // This would require integration with allocation-service and user-service
        // For now, publish event
        kafkaProducerUtil.sendMessage("timelog.default.notification",
                "SYSTEM",
                "Time log default notification check");

        log.info("Time log default notifications sent");
    }
}

