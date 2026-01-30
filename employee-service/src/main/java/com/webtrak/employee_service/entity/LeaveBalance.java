package com.webtrak.employee_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Leave Balance Entity
 * Tracks leave balance per month
 */
@Entity
@Table(name = "leave_balances", indexes = {
    @Index(name = "idx_user_year_month", columnList = "user_id, year, month")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "month", nullable = false)
    private Integer month; // 1-12

    @Column(name = "primary_leave")
    @Builder.Default
    private Double primaryLeave = 0.0; // Jan-Jul: 1.5 days/month

    @Column(name = "secondary_leave")
    @Builder.Default
    private Double secondaryLeave = 0.0; // Aug-Dec: 1.5 days/month

    @Column(name = "carry_forward")
    @Builder.Default
    private Double carryForward = 0.0; // From previous year

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

