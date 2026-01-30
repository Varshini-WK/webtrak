package com.webtrak.admin_service.scheduler;

import com.webtrak.admin_service.repository.AllocationRepository;
import com.webtrak.admin_service.service.AllocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Scheduled Jobs for Allocation Service
 * Daily at 12:00 AM - Deactivates allocations where end date has passed
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AllocationScheduler {

    private final AllocationRepository allocationRepository;
    private final AllocationService allocationService;

    @Scheduled(cron = "0 0 0 * * ?") // Daily at 12:00 AM
    @Transactional
    public void deactivateExpiredAllocations() {
        log.info("Running scheduled job: Deactivate expired allocations");

        LocalDate today = LocalDate.now();
        List<com.webtrak.admin_service.entity.Allocation> expiredAllocations =
                allocationRepository.findExpiredAllocations(today);

        for (com.webtrak.admin_service.entity.Allocation allocation : expiredAllocations) {
            allocation.setIsActive(false);
            allocationRepository.save(allocation);

            // Recompute BENCH allocation
            allocationService.updateBenchAllocation(allocation.getUser().getId());
        }

        log.info("Deactivated {} expired allocations", expiredAllocations.size());
    }
}

