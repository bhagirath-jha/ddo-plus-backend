package com.example.ddo.projectrole.application.service;

import com.example.ddo.config.SecurityContextUtil;
import com.example.ddo.projectrole.domain.entity.ProjectRole;
import com.example.ddo.projectrole.domain.repository.ProjectRoleRepository;
import com.example.ddo.projectrole.presentation.dto.ProjectRoleCreateRequestDTO;
import com.example.ddo.projectrole.presentation.dto.ProjectRoleResponseDTO;
import com.example.ddo.projectrole.presentation.dto.ProjectRoleUpdateRequestDTO;
import com.example.ddo.projectrole.presentation.exception.DuplicateProjectRoleException;
import com.example.ddo.projectrole.presentation.exception.ProjectRoleNotFoundException;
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
public class ProjectRoleService {

    private final ProjectRoleRepository projectRoleRepository;
    private final SecurityContextUtil securityContextUtil;

    @Transactional(readOnly = true)
    public List<ProjectRoleResponseDTO> getProjectRoles(Long id) {
        List<ProjectRole> list = projectRoleRepository.findByFilters(id);
        return list.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    public ProjectRoleResponseDTO createProjectRole(ProjectRoleCreateRequestDTO request) {
        log.info("Creating new project role with name: {}", request.getName());

        if (projectRoleRepository.findByName(request.getName()).isPresent()) {
            throw new DuplicateProjectRoleException("Project role with name '" + request.getName() + "' already exists");
        }

        Long currentUserId = securityContextUtil.getCurrentUserId();

        ProjectRole projectRole = ProjectRole.builder()
                .name(request.getName())
                .description(request.getDescription())
                .isActive("true")
                .createdById(currentUserId)
                .updatedById(currentUserId)
                .build();

        try {
            ProjectRole saved = projectRoleRepository.save(projectRole);
            log.info("Project role created with ID: {}", saved.getId());
            return toResponseDTO(saved);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation creating project role: {}", e.getMessage());
            throw new DuplicateProjectRoleException("Project role creation failed: " + e.getMessage());
        }
    }

    public ProjectRoleResponseDTO updateProjectRole(Long id, ProjectRoleUpdateRequestDTO request) {
        log.info("Updating project role ID: {}", id);

        ProjectRole projectRole = projectRoleRepository.findById(id)
                .orElseThrow(() -> new ProjectRoleNotFoundException("Project role with ID " + id + " not found"));

        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            if (projectRoleRepository.existsByNameExcludingId(request.getName(), id)) {
                throw new DuplicateProjectRoleException("Project role with name '" + request.getName() + "' already exists");
            }
            projectRole.setName(request.getName());
        }
        if (request.getDescription() != null) {
            projectRole.setDescription(request.getDescription());
        }
        if (request.getIsActive() != null) {
            projectRole.setIsActive(request.getIsActive());
        }

        Long currentUserId = securityContextUtil.getCurrentUserId();
        projectRole.setUpdatedById(currentUserId);

        try {
            ProjectRole updated = projectRoleRepository.save(projectRole);
            log.info("Project role updated with ID: {}", updated.getId());
            return toResponseDTO(updated);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation updating project role: {}", e.getMessage());
            throw new DuplicateProjectRoleException("Project role update failed: " + e.getMessage());
        }
    }

    public void deleteProjectRole(Long id) {
        log.info("Deleting project role ID: {}", id);

        ProjectRole projectRole = projectRoleRepository.findById(id)
                .orElseThrow(() -> new ProjectRoleNotFoundException("Project role with ID " + id + " not found"));

        projectRoleRepository.delete(projectRole);
        log.info("Project role deleted with ID: {}", id);
    }

    private ProjectRoleResponseDTO toResponseDTO(ProjectRole pr) {
        return ProjectRoleResponseDTO.builder()
                .id(pr.getId())
                .name(pr.getName())
                .description(pr.getDescription())
                .isActive(pr.getIsActive())
                .sort(pr.getSort())
                .createdById(pr.getCreatedById())
                .updatedById(pr.getUpdatedById())
                .createdAt(pr.getCreatedAt())
                .updatedAt(pr.getUpdatedAt())
                .build();
    }
}
