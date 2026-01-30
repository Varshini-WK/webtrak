package com.webtrak.admin_service.repository;

import com.webtrak.admin_service.entity.Project;
import com.webtrak.admin_service.enum_.ProjectType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Project entity
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByProjectCode(String projectCode);

    boolean existsByProjectCode(String projectCode);

    boolean existsByProjectName(String projectName);

    @Query("SELECT p FROM Project p WHERE " +
           "(:searchTerm IS NULL OR " +
           "LOWER(p.projectCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.projectName) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Project> searchProjects(@Param("searchTerm") String searchTerm, Pageable pageable);

    Page<Project> findByManagerId(Long managerId, Pageable pageable);
}

