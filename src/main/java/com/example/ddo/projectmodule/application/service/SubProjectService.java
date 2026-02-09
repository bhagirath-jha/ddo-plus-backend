package com.example.ddo.projectmodule.application.service;

import com.example.ddo.config.SecurityContextUtil;
import com.example.ddo.projectmodule.domain.entity.SubProject;
import com.example.ddo.projectmodule.domain.repository.SubProjectRepository;
import com.example.ddo.projectmodule.presentation.dto.ProjectModuleCreateRequestDTO;
import com.example.ddo.projectmodule.presentation.dto.ProjectModuleResponseDTO;
import com.example.ddo.projectmodule.presentation.dto.ProjectModuleUpdateRequestDTO;
import com.example.ddo.projectmodule.presentation.exception.SubProjectNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SubProjectService {

    private final SubProjectRepository subProjectRepository;
    private final SecurityContextUtil securityContextUtil;

    @Transactional(readOnly = true)
    public List<ProjectModuleResponseDTO> getProjectModules(Long id, Long projectId) {
        List<SubProject> list = subProjectRepository.findByFilters(id, projectId);
        return list.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    public ProjectModuleResponseDTO createProjectModule(ProjectModuleCreateRequestDTO request) {
        log.info("Creating new project module for project ID: {}", request.getProjectId());

        Long currentUserId = securityContextUtil.getCurrentUserId();

        SubProject subProject = SubProject.builder()
                .projectModule(request.getProjectModule())
                .description(request.getDescription())
                .fkWttProjectId(request.getProjectId())
                .sort(request.getSort())
                .createdById(currentUserId)
                .updatedById(currentUserId)
                .build();

        try {
            SubProject saved = subProjectRepository.save(subProject);
            log.info("Project module created successfully with ID: {}", saved.getId());
            return toResponseDTO(saved);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation while creating project module: {}", e.getMessage());
            throw new RuntimeException("Project module creation failed: " + e.getMessage());
        }
    }

    public ProjectModuleResponseDTO updateProjectModule(Long id, ProjectModuleUpdateRequestDTO request) {
        log.info("Updating project module with ID: {}", id);

        SubProject subProject = subProjectRepository.findById(id)
                .orElseThrow(() -> new SubProjectNotFoundException("Project module with ID " + id + " not found"));

        if (request.getProjectModule() != null) {
            subProject.setProjectModule(request.getProjectModule());
        }
        if (request.getDescription() != null) {
            subProject.setDescription(request.getDescription());
        }
        if (request.getProjectId() != null) {
            subProject.setFkWttProjectId(request.getProjectId());
        }
        if (request.getSort() != null) {
            subProject.setSort(request.getSort());
        }

        Long currentUserId = securityContextUtil.getCurrentUserId();
        subProject.setUpdatedById(currentUserId);

        try {
            SubProject updated = subProjectRepository.save(subProject);
            log.info("Project module updated successfully with ID: {}", updated.getId());
            return toResponseDTO(updated);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation while updating project module: {}", e.getMessage());
            throw new RuntimeException("Project module update failed: " + e.getMessage());
        }
    }

    public void deleteProjectModule(Long id) {
        log.info("Deleting project module with ID: {}", id);

        SubProject subProject = subProjectRepository.findById(id)
                .orElseThrow(() -> new SubProjectNotFoundException("Project module with ID " + id + " not found"));

        subProjectRepository.delete(subProject);
        log.info("Project module deleted successfully with ID: {}", id);
    }

    private ProjectModuleResponseDTO toResponseDTO(SubProject sp) {
        return ProjectModuleResponseDTO.builder()
                .id(sp.getId())
                .projectModule(sp.getProjectModule())
                .description(sp.getDescription())
                .projectId(sp.getFkWttProjectId())
                .sort(sp.getSort())
                .createdById(sp.getCreatedById())
                .updatedById(sp.getUpdatedById())
                .createdAt(sp.getCreatedAt())
                .updatedAt(sp.getUpdatedAt())
                .build();
    }
}
