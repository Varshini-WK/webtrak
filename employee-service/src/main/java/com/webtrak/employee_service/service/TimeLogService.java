package com.webtrak.employee_service.service;

import com.webtrak.employee_service.dto.request.ApproveTimeLogRequest;
import com.webtrak.employee_service.dto.request.CreateTimeLogRequest;
import com.webtrak.employee_service.dto.response.TimeLogResponse;
import com.webtrak.employee_service.entity.TimeLog;
import com.webtrak.employee_service.enum_.TimeLogStatus;
import com.webtrak.employee_service.exception.ResourceNotFoundException;
import com.webtrak.employee_service.exception.UnauthorizedException;
import com.webtrak.employee_service.repository.TimeLogRepository;
import com.webtrak.employee_service.util.KafkaProducerUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Time Log Service
 * Handles time logging and approval
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TimeLogService {

    private final TimeLogRepository timeLogRepository;
    private final KafkaProducerUtil kafkaProducerUtil;

    /**
     * Create time log entry
     * Employees can log time only for projects they are allocated to
     */
    @Transactional
    public TimeLogResponse createTimeLog(CreateTimeLogRequest request, Long userId) {
        log.info("Creating time log for user ID: {} on project ID: {}", userId, request.getProjectId());

        // Validate hours (0-3 hours per entry)
        if (request.getHours() < 0 || request.getHours() > 3.0) {
            throw new IllegalArgumentException("Logged hours must be between 0 and 3 hours per entry");
        }

        // Validate allocation - would require allocation-service integration
        // For now, basic validation

        // Cannot log time beyond allocation end date - would require allocation-service integration

        // Create time log
        TimeLog timeLog = TimeLog.builder()
                .userId(userId)
                .projectId(request.getProjectId())
                .logDate(request.getLogDate())
                .hours(request.getHours())
                .description(request.getDescription())
                .status(TimeLogStatus.SUBMITTED)
                .build();

        TimeLog savedTimeLog = timeLogRepository.save(timeLog);

        // Publish event
        kafkaProducerUtil.sendMessage("timelog.submitted",
                savedTimeLog.getId().toString(),
                "Time log submitted: " + savedTimeLog.getId());

        log.info("Time log created successfully with ID: {}", savedTimeLog.getId());
        return mapToResponse(savedTimeLog);
    }

    /**
     * Approve/reject time log
     * Only project manager of that specific project can approve/reject
     */
    @Transactional
    public TimeLogResponse approveTimeLog(Long timeLogId, ApproveTimeLogRequest request, Long approverId) {
        log.info("Processing time log approval for ID: {} by approver: {}", timeLogId, approverId);

        TimeLog timeLog = timeLogRepository.findById(timeLogId)
                .orElseThrow(() -> new ResourceNotFoundException("Time log not found with ID: " + timeLogId));

        // Only project manager can approve - would require project-service integration
        // For now, basic validation

        if (request.getIsApproved()) {
            timeLog.setStatus(TimeLogStatus.APPROVED);
        } else {
            timeLog.setStatus(TimeLogStatus.REJECTED);
            if (request.getRejectionMessage() == null || request.getRejectionMessage().isEmpty()) {
                throw new IllegalArgumentException("Rejection requires a message");
            }
        }

        TimeLog updatedTimeLog = timeLogRepository.save(timeLog);

        // Publish event
        kafkaProducerUtil.sendMessage("timelog.approved",
                updatedTimeLog.getId().toString(),
                "Time log " + (request.getIsApproved() ? "approved" : "rejected"));

        return mapToResponse(updatedTimeLog);
    }

    /**
     * Batch approve/reject time logs by date range
     */
    @Transactional
    public void batchApproveTimeLogs(Long userId, Long projectId, LocalDate fromDate, LocalDate toDate,
                                     ApproveTimeLogRequest request, Long approverId) {
        log.info("Batch approving time logs for user: {}, project: {}, from: {}, to: {}",
                userId, projectId, fromDate, toDate);

        Pageable pageable = PageRequest.of(0, 1000);
        Page<TimeLog> timeLogs = timeLogRepository.searchTimeLogs(
                userId, projectId, TimeLogStatus.SUBMITTED, fromDate, toDate, pageable);

        for (TimeLog timeLog : timeLogs.getContent()) {
            approveTimeLog(timeLog.getId(), request, approverId);
        }
    }

    /**
     * Update time log
     * Employee can edit their own time log if status is SUBMITTED
     */
    @Transactional
    public TimeLogResponse updateTimeLog(Long timeLogId, CreateTimeLogRequest request, Long userId) {
        log.info("Updating time log ID: {}", timeLogId);

        TimeLog timeLog = timeLogRepository.findById(timeLogId)
                .orElseThrow(() -> new ResourceNotFoundException("Time log not found with ID: " + timeLogId));

        // Can update only own time logs
        if (!timeLog.getUserId().equals(userId)) {
            throw new UnauthorizedException("You can only update your own time logs");
        }

        // Can update only if status is SUBMITTED
        if (timeLog.getStatus() != TimeLogStatus.SUBMITTED) {
            throw new IllegalArgumentException("Can update only submitted time logs");
        }

        // Update fields
        timeLog.setProjectId(request.getProjectId());
        timeLog.setLogDate(request.getLogDate());
        timeLog.setHours(request.getHours());
        timeLog.setDescription(request.getDescription());

        TimeLog updatedTimeLog = timeLogRepository.save(timeLog);
        return mapToResponse(updatedTimeLog);
    }

    /**
     * Delete time log
     * Employee can delete their own time log
     */
    @Transactional
    public void deleteTimeLog(Long timeLogId, Long userId) {
        log.info("Deleting time log ID: {}", timeLogId);

        TimeLog timeLog = timeLogRepository.findById(timeLogId)
                .orElseThrow(() -> new ResourceNotFoundException("Time log not found with ID: " + timeLogId));

        // Can delete only own time logs
        if (!timeLog.getUserId().equals(userId)) {
            throw new UnauthorizedException("You can only delete your own time logs");
        }

        timeLogRepository.delete(timeLog);
    }

    /**
     * Get time logs by user
     */
    public Page<TimeLogResponse> getTimeLogsByUser(Long userId, Long projectId, LocalDate fromDate, LocalDate toDate,
                                                   TimeLogStatus status, int page, int size) {
        log.info("Fetching time logs for user ID: {}", userId);
        Pageable pageable = PageRequest.of(page, size);
        Page<TimeLog> timeLogs = timeLogRepository.searchTimeLogs(
                userId, projectId, status, fromDate, toDate, pageable);
        return timeLogs.map(this::mapToResponse);
    }

    /**
     * Get time logs by project
     * Manager can view time logs for their projects
     */
    public Page<TimeLogResponse> getTimeLogsByProject(Long projectId, LocalDate fromDate, LocalDate toDate,
                                                      TimeLogStatus status, int page, int size) {
        log.info("Fetching time logs for project ID: {}", projectId);
        Pageable pageable = PageRequest.of(page, size);
        Page<TimeLog> timeLogs = timeLogRepository.searchTimeLogs(
                null, projectId, status, fromDate, toDate, pageable);
        return timeLogs.map(this::mapToResponse);
    }

    /**
     * Get total hours logged per day for user
     */
    public Double getTotalHoursByDate(Long userId, LocalDate date) {
        log.info("Fetching total hours for user ID: {} on date: {}", userId, date);
        Double totalHours = timeLogRepository.getTotalHoursByUserAndDate(userId, date, TimeLogStatus.APPROVED);
        return totalHours != null ? totalHours : 0.0;
    }

    private TimeLogResponse mapToResponse(TimeLog timeLog) {
        return TimeLogResponse.builder()
                .id(timeLog.getId())
                .userId(timeLog.getUserId())
                .projectId(timeLog.getProjectId())
                .logDate(timeLog.getLogDate())
                .hours(timeLog.getHours())
                .description(timeLog.getDescription())
                .status(timeLog.getStatus())
                .createdAt(timeLog.getCreatedAt())
                .updatedAt(timeLog.getUpdatedAt())
                .build();
    }
}

