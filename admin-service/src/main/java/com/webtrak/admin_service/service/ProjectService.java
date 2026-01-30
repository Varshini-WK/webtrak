package com.webtrak.admin_service.service;

import com.webtrak.admin_service.dto.request.CreateProjectRequest;
import com.webtrak.admin_service.dto.response.ProjectResponse;
import com.webtrak.admin_service.entity.Project;
import com.webtrak.admin_service.exception.ResourceNotFoundException;
import com.webtrak.admin_service.repository.ProjectRepository;
import com.webtrak.admin_service.util.KafkaProducerUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

/**
 * Project Service
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final KafkaProducerUtil kafkaProducerUtil;

    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request, String createdBy) {
        log.info("Creating project with code: {}", request.getProjectCode());

        if (projectRepository.existsByProjectCode(request.getProjectCode())) {
            throw new IllegalArgumentException("Project with code " + request.getProjectCode() + " already exists");
        }

        if (projectRepository.existsByProjectName(request.getProjectName())) {
            throw new IllegalArgumentException("Project with name " + request.getProjectName() + " already exists");
        }

        Project project = Project.builder()
                .projectCode(request.getProjectCode())
                .projectName(request.getProjectName())
                .projectType(request.getProjectType())
                .description(request.getDescription())
                .managerId(request.getManagerId())
                .createdBy(createdBy)
                .build();

        Project savedProject = projectRepository.save(project);

        kafkaProducerUtil.sendMessage("project.created", savedProject.getId().toString(),
                "Project created: " + savedProject.getProjectCode());

        log.info("Project created successfully with ID: {}", savedProject.getId());
        return mapToResponse(savedProject);
    }

    public ProjectResponse getProjectByCode(String projectCode) {
        log.info("Fetching project by code: {}", projectCode);
        Project project = projectRepository.findByProjectCode(projectCode)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with code: " + projectCode));
        return mapToResponse(project);
    }

    public ProjectResponse getProjectById(Long id) {
        log.info("Fetching project by ID: {}", id);
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + id));
        return mapToResponse(project);
    }

    public Project getProjectEntityById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + id));
    }

    public Page<ProjectResponse> getAllProjects(String searchTerm, int page, int size) {
        log.info("Fetching all projects with search term: {}", searchTerm);
        Pageable pageable = PageRequest.of(page, size);
        Page<Project> projects = projectRepository.searchProjects(searchTerm, pageable);
        return projects.map(this::mapToResponse);
    }

    public Page<ProjectResponse> getProjectsByManager(Long managerId, int page, int size) {
        log.info("Fetching projects for manager ID: {}", managerId);
        Pageable pageable = PageRequest.of(page, size);
        Page<Project> projects = projectRepository.findByManagerId(managerId, pageable);
        return projects.map(this::mapToResponse);
    }

    private ProjectResponse mapToResponse(Project project) {
        return ProjectResponse.builder()
                .id(project.getId())
                .projectCode(project.getProjectCode())
                .projectName(project.getProjectName())
                .projectType(project.getProjectType())
                .description(project.getDescription())
                .managerId(project.getManagerId())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }
}

