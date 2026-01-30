package com.webtrak.admin_service.entity;

import com.webtrak.admin_service.enum_.AllocationType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Allocation Entity
 * Represents employee allocation to projects
 */
@Entity
@Table(name = "allocations", indexes = {
    @Index(name = "idx_user_project", columnList = "user_id, project_id"),
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_project_id", columnList = "project_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Allocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // REFACTORED: Changed from Long userId to JPA relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // REFACTORED: Changed from Long projectId to JPA relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Enumerated(EnumType.STRING)
    @Column(name = "allocation_type", nullable = false)
    private AllocationType allocationType;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "hours_per_day", nullable = false)
    private Double hoursPerDay; // Max 8 hours per day

    @Column(name = "allocation_role")
    private String allocationRole; // PM, DM, AM, etc.

    @Column(name = "is_manager")
    @Builder.Default
    private Boolean isManager = false; // If true, automatically assigns MANAGER role

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "locked_in_date")
    private LocalDate lockedInDate; // For LOCKED allocations

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_by")
    private String createdBy;
}

