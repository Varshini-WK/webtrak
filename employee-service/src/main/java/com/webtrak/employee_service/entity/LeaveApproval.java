package com.webtrak.employee_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Leave Approval Entity
 * Tracks manager and HR approvals
 */
@Entity
@Table(name = "leave_approvals", indexes = {
    @Index(name = "idx_request_id", columnList = "request_id"),
    @Index(name = "idx_approver_id", columnList = "approver_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveApproval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_id", nullable = false)
    private Long requestId;

    @Column(name = "approver_id", nullable = false)
    private Long approverId; // User ID of approver

    @Column(name = "approver_type", nullable = false)
    private String approverType; // MANAGER, HR, SYSTEM

    @Column(name = "project_id")
    private Long projectId; // For manager approvals

    @Column(name = "is_approved", nullable = false)
    private Boolean isApproved;

    @Column(name = "rejection_message")
    private String rejectionMessage;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}

