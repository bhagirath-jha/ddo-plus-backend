package com.example.ddo.projectresource.application.service;

import com.example.ddo.config.SecurityContextUtil;
import com.example.ddo.projectresource.domain.entity.ProjectResource;
import com.example.ddo.projectresource.domain.repository.ProjectResourceRepository;
import com.example.ddo.projectresource.presentation.dto.ProjectResourceCreateRequestDTO;
import com.example.ddo.projectresource.presentation.dto.ProjectResourceResponseDTO;
import com.example.ddo.projectresource.presentation.dto.ProjectResourceUpdateRequestDTO;
import com.example.ddo.projectresource.presentation.exception.ProjectResourceNotFoundException;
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
public class ProjectResourceService {

    private final ProjectResourceRepository repository;
    private final SecurityContextUtil securityContextUtil;

    @Transactional(readOnly = true)
    public List<ProjectResourceResponseDTO> getProjectResources(
            Long id, Long projectId, Long employeeId, String isActive, Long subProjectId) {
        List<ProjectResource> list = repository.findByFilters(id, projectId, employeeId, isActive, subProjectId);
        return list.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    public ProjectResourceResponseDTO createProjectResource(ProjectResourceCreateRequestDTO request) {
        log.info("Creating project resource for project: {}, employee: {}",
                request.getFkWttProjectId(), request.getFkWttEmployeeId());

        Long currentUserId = securityContextUtil.getCurrentUserId();

        ProjectResource entity = ProjectResource.builder()
                .fkWttProjectId(request.getFkWttProjectId())
                .fkWttEmployeeId(request.getFkWttEmployeeId())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .allocPercent(request.getAllocPercent())
                .isActive(request.getIsActive() != null ? request.getIsActive() : "true")
                .description(request.getDescription())
                .fkWttProjectResourcesId(request.getFkWttProjectResourcesId())
                .resource(request.getResource() != null ? request.getResource() : "true")
                .fkWttProjectRolesId(request.getFkWttProjectRolesId())
                .fkRmId(request.getFkRmId())
                .fkRequestedBy(request.getFkRequestedBy())
                .fkWttSubProjectId(request.getFkWttSubProjectId())
                .sort(request.getSort())
                .createdById(currentUserId)
                .updatedById(currentUserId)
                .build();

        try {
            ProjectResource saved = repository.save(entity);
            log.info("Project resource created with ID: {}", saved.getId());
            return toResponseDTO(saved);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation creating project resource: {}", e.getMessage());
            throw new RuntimeException("Project resource creation failed: " + e.getMessage());
        }
    }

    public ProjectResourceResponseDTO updateProjectResource(Long id, ProjectResourceUpdateRequestDTO request) {
        log.info("Updating project resource ID: {}", id);

        ProjectResource entity = repository.findById(id)
                .orElseThrow(() -> new ProjectResourceNotFoundException(
                        "Project resource with ID " + id + " not found"));

        if (request.getFkWttProjectId() != null) entity.setFkWttProjectId(request.getFkWttProjectId());
        if (request.getFkWttEmployeeId() != null) entity.setFkWttEmployeeId(request.getFkWttEmployeeId());
        if (request.getStartDate() != null) entity.setStartDate(request.getStartDate());
        if (request.getEndDate() != null) entity.setEndDate(request.getEndDate());
        if (request.getAllocPercent() != null) entity.setAllocPercent(request.getAllocPercent());
        if (request.getIsActive() != null) entity.setIsActive(request.getIsActive());
        if (request.getDescription() != null) entity.setDescription(request.getDescription());
        if (request.getFkWttProjectResourcesId() != null) entity.setFkWttProjectResourcesId(request.getFkWttProjectResourcesId());
        if (request.getResource() != null) entity.setResource(request.getResource());
        if (request.getFkWttProjectRolesId() != null) entity.setFkWttProjectRolesId(request.getFkWttProjectRolesId());
        if (request.getFkRmId() != null) entity.setFkRmId(request.getFkRmId());
        if (request.getFkRequestedBy() != null) entity.setFkRequestedBy(request.getFkRequestedBy());
        if (request.getFkWttSubProjectId() != null) entity.setFkWttSubProjectId(request.getFkWttSubProjectId());
        if (request.getSort() != null) entity.setSort(request.getSort());

        entity.setUpdatedById(securityContextUtil.getCurrentUserId());

        try {
            ProjectResource updated = repository.save(entity);
            log.info("Project resource updated with ID: {}", updated.getId());
            return toResponseDTO(updated);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation updating project resource: {}", e.getMessage());
            throw new RuntimeException("Project resource update failed: " + e.getMessage());
        }
    }

    public void deleteProjectResource(Long id) {
        log.info("Deleting project resource ID: {}", id);

        ProjectResource entity = repository.findById(id)
                .orElseThrow(() -> new ProjectResourceNotFoundException(
                        "Project resource with ID " + id + " not found"));

        repository.delete(entity);
        log.info("Project resource deleted with ID: {}", id);
    }

    private ProjectResourceResponseDTO toResponseDTO(ProjectResource p) {
        return ProjectResourceResponseDTO.builder()
                .id(p.getId())
                .fkWttProjectId(p.getFkWttProjectId())
                .fkWttEmployeeId(p.getFkWttEmployeeId())
                .startDate(p.getStartDate())
                .endDate(p.getEndDate())
                .allocPercent(p.getAllocPercent())
                .isActive(p.getIsActive())
                .description(p.getDescription())
                .fkWttProjectResourcesId(p.getFkWttProjectResourcesId())
                .resource(p.getResource())
                .fkWttProjectRolesId(p.getFkWttProjectRolesId())
                .fkRmId(p.getFkRmId())
                .fkRequestedBy(p.getFkRequestedBy())
                .fkWttSubProjectId(p.getFkWttSubProjectId())
                .sort(p.getSort())
                .createdById(p.getCreatedById())
                .updatedById(p.getUpdatedById())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
