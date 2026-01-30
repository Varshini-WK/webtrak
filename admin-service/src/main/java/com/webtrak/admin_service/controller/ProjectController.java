package com.webtrak.admin_service.controller;

import com.webtrak.admin_service.dto.request.CreateProjectRequest;
import com.webtrak.admin_service.dto.response.ProjectResponse;
import com.webtrak.admin_service.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Project Controller
 */
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Project Management", description = "APIs for project management operations")
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    @Operation(summary = "Create a new project", description = "Only ADMIN or HR can create projects")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request,
            Authentication authentication) {
        String createdBy = authentication.getName();
        ProjectResponse response = projectService.createProject(request, createdBy);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get project by ID")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long id) {
        ProjectResponse response = projectService.getProjectById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/code/{projectCode}")
    @Operation(summary = "Get project by code")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ProjectResponse> getProjectByCode(@PathVariable String projectCode) {
        ProjectResponse response = projectService.getProjectByCode(projectCode);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all projects", description = "HR can view all projects with pagination")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<Page<ProjectResponse>> getAllProjects(
            @RequestParam(required = false) String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<ProjectResponse> response = projectService.getAllProjects(searchTerm, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/manager/{managerId}")
    @Operation(summary = "Get projects by manager", description = "Managers can view projects they manage")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Page<ProjectResponse>> getProjectsByManager(
            @PathVariable Long managerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<ProjectResponse> response = projectService.getProjectsByManager(managerId, page, size);
        return ResponseEntity.ok(response);
    }
}

