package com.webtrak.admin_service.repository;

import com.webtrak.admin_service.entity.Allocation;
import com.webtrak.admin_service.enum_.AllocationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Allocation entity
 */
@Repository
public interface AllocationRepository extends JpaRepository<Allocation, Long> {

    // REFACTORED: Use relationship
    List<Allocation> findByUser_Id(Long userId);

    // REFACTORED: Use relationship
    List<Allocation> findByProject_Id(Long projectId);

    // REFACTORED: Use relationship
    List<Allocation> findByUser_IdAndIsActive(Long userId, Boolean isActive);

    // REFACTORED: Updated query to use relationships
    @Query("SELECT a FROM Allocation a WHERE " +
           "a.user.id = :userId AND " +
           "a.project.id = :projectId AND " +
           "a.isActive = true AND " +
           "((a.startDate <= :endDate AND (a.endDate IS NULL OR a.endDate >= :startDate)))")
    List<Allocation> findOverlappingAllocations(
            @Param("userId") Long userId,
            @Param("projectId") Long projectId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // REFACTORED: Updated query to use relationships
    @Query("SELECT a FROM Allocation a WHERE " +
           "(:projectId IS NULL OR a.project.id = :projectId) AND " +
           "(:userId IS NULL OR a.user.id = :userId) AND " +
           "(:allocationType IS NULL OR a.allocationType = :allocationType) AND " +
           "(:role IS NULL OR a.allocationRole = :role) AND " +
           "(:searchTerm IS NULL OR CAST(a.user.id AS string) LIKE CONCAT('%', :searchTerm, '%') OR " +
           "CAST(a.project.id AS string) LIKE CONCAT('%', :searchTerm, '%'))")
    Page<Allocation> searchAllocations(
            @Param("projectId") Long projectId,
            @Param("userId") Long userId,
            @Param("allocationType") AllocationType allocationType,
            @Param("role") String role,
            @Param("searchTerm") String searchTerm,
            Pageable pageable
    );

    @Query("SELECT a FROM Allocation a WHERE a.endDate < :today AND a.isActive = true")
    List<Allocation> findExpiredAllocations(@Param("today") LocalDate today);

    // REFACTORED: Use relationships
    Optional<Allocation> findByUser_IdAndProject_IdAndAllocationTypeAndIsActive(
            Long userId, Long projectId, AllocationType allocationType, Boolean isActive
    );

   // void save(Allocation allocation);
}

