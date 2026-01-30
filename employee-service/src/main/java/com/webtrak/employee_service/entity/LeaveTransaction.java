package com.webtrak.employee_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Leave Transaction Entity
 * Tracks all leave deductions and awards
 */
@Entity
@Table(name = "leave_transactions", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_request_id", columnList = "request_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "request_id")
    private Long requestId; // Reference to leave request

    @Column(name = "transaction_type", nullable = false)
    private String transactionType; // DEDUCTION, AWARD, REVERT

    @Column(name = "primary_leave_change")
    private Double primaryLeaveChange; // Positive for award, negative for deduction

    @Column(name = "secondary_leave_change")
    private Double secondaryLeaveChange;

    @Column(name = "description")
    private String description;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}

