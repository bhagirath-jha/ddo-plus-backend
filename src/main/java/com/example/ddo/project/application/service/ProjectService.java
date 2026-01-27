package com.example.ddo.project.application.service;

import com.example.ddo.config.SecurityContextUtil;
import com.example.ddo.customer.domain.repository.CustomerRepository;
import com.example.ddo.businessunit.domain.repository.BusinessUnitRepository;
import com.example.ddo.currency.domain.repository.CurrencyRepository;
import com.example.ddo.paymentterm.domain.repository.PaymentTermRepository;
import com.example.ddo.project.domain.entity.Project;
import com.example.ddo.project.domain.repository.ProjectRepository;
import com.example.ddo.project.presentation.dto.ProjectCreateRequestDTO;
import com.example.ddo.project.presentation.dto.ProjectResponseDTO;
import com.example.ddo.project.presentation.dto.ProjectUpdateRequestDTO;
import com.example.ddo.project.presentation.exception.ProjectNotFoundException;
import com.example.ddo.project.presentation.exception.DuplicateProjectException;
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
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final CustomerRepository customerRepository;
    private final BusinessUnitRepository businessUnitRepository;
    private final CurrencyRepository currencyRepository;
    private final PaymentTermRepository paymentTermRepository;
    private final SecurityContextUtil securityContextUtil;

    /**
     * Get projects with optional filters
     * Always excludes soft-deleted projects (isActive = false)
     */
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjects(Long id, String projectStatus, 
                                                Long customerId, Long businessUnitId) {
        // Repository query automatically filters by isActive = true
        // Soft-deleted projects are excluded from results
        List<Project> projects = projectRepository.findByFilters(id, projectStatus, customerId, businessUnitId);
        return projects.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Create a new project
     */
    public ProjectResponseDTO createProject(ProjectCreateRequestDTO request) {
        log.info("Creating new project with name: {}", request.getName());

        // Validate name uniqueness
        if (projectRepository.findByName(request.getName()).isPresent()) {
            throw new DuplicateProjectException("Project with name '" + request.getName() + "' already exists");
        }

        // Validate purchaseOrder uniqueness if provided
        if (request.getPurchaseOrder() != null && !request.getPurchaseOrder().trim().isEmpty()) {
            if (projectRepository.findByPurchaseOrder(request.getPurchaseOrder()).isPresent()) {
                throw new DuplicateProjectException("Project with purchase order '" + request.getPurchaseOrder() + "' already exists");
            }
        }

        // Validate FK references exist
        if (!customerRepository.findById(request.getCustomerId()).isPresent()) {
            throw new IllegalArgumentException("Customer with ID " + request.getCustomerId() + " not found");
        }
        if (!businessUnitRepository.findById(request.getBusinessUnitId()).isPresent()) {
            throw new IllegalArgumentException("Business Unit with ID " + request.getBusinessUnitId() + " not found");
        }
        if (!currencyRepository.findById(request.getCurrencyId()).isPresent()) {
            throw new IllegalArgumentException("Currency with ID " + request.getCurrencyId() + " not found");
        }
        if (!paymentTermRepository.findById(request.getPaymentTermId()).isPresent()) {
            throw new IllegalArgumentException("Payment Term with ID " + request.getPaymentTermId() + " not found");
        }

        // Get current user ID from JWT
        Long currentUserId = securityContextUtil.getCurrentUserId();

        // Build entity
        Project project = Project.builder()
                .name(request.getName())
                .purchaseOrder(request.getPurchaseOrder())
                .sowEndDate(request.getSowEndDate())
                .fkWttCustomerId(request.getCustomerId())
                .fkWttBusinessUnitId(request.getBusinessUnitId())
                .locationCity(request.getLocationCity())
                .locationCountry(request.getLocationCountry())
                .pocName(request.getPocName())
                .pocEmail(request.getPocEmail())
                .projectType(request.getProjectType())
                .fkWttPaymentTermId(request.getPaymentTermId())
                .fkWttCurrencyId(request.getCurrencyId())
                .projectStatus(request.getProjectStatus() != null ? request.getProjectStatus() : "Active")
                .isActive(true)
                .isDeleted("false") // Explicitly set for clarity (also set by @PrePersist)
                .createdById(currentUserId)
                .updatedById(currentUserId)
                .build();

        try {
            Project savedProject = projectRepository.save(project);
            log.info("Project created successfully with ID: {}", savedProject.getId());
            return toResponseDTO(savedProject);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation while creating project: {}", e.getMessage());
            throw new DuplicateProjectException("Project creation failed due to constraint violation: " + e.getMessage());
        }
    }

    /**
     * Update an existing project
     */
    public ProjectResponseDTO updateProject(Long id, ProjectUpdateRequestDTO request) {
        log.info("Updating project with ID: {}", id);

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException("Project with ID " + id + " not found"));

        // Validate name uniqueness (exclude current project)
        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            if (projectRepository.existsByNameExcludingId(request.getName(), id)) {
                throw new DuplicateProjectException("Project with name '" + request.getName() + "' already exists");
            }
            project.setName(request.getName());
        }

        // Validate purchaseOrder uniqueness (exclude current project)
        if (request.getPurchaseOrder() != null && !request.getPurchaseOrder().trim().isEmpty()) {
            if (projectRepository.existsByPurchaseOrderExcludingId(request.getPurchaseOrder(), id)) {
                throw new DuplicateProjectException("Project with purchase order '" + request.getPurchaseOrder() + "' already exists");
            }
            project.setPurchaseOrder(request.getPurchaseOrder());
        }
        if (request.getSowEndDate() != null) {
            project.setSowEndDate(request.getSowEndDate());
        }

        // Update fields
        if (request.getCustomerId() != null) {
            if (!customerRepository.findById(request.getCustomerId()).isPresent()) {
                throw new IllegalArgumentException("Customer with ID " + request.getCustomerId() + " not found");
            }
            project.setFkWttCustomerId(request.getCustomerId());
        }
        if (request.getBusinessUnitId() != null) {
            if (!businessUnitRepository.findById(request.getBusinessUnitId()).isPresent()) {
                throw new IllegalArgumentException("Business Unit with ID " + request.getBusinessUnitId() + " not found");
            }
            project.setFkWttBusinessUnitId(request.getBusinessUnitId());
        }
        if (request.getLocationCity() != null) {
            project.setLocationCity(request.getLocationCity());
        }
        if (request.getLocationCountry() != null) {
            project.setLocationCountry(request.getLocationCountry());
        }
        if (request.getPocName() != null) {
            project.setPocName(request.getPocName());
        }
        if (request.getPocEmail() != null) {
            project.setPocEmail(request.getPocEmail());
        }
        if (request.getProjectType() != null) {
            project.setProjectType(request.getProjectType());
        }
        if (request.getPaymentTermId() != null) {
            if (!paymentTermRepository.findById(request.getPaymentTermId()).isPresent()) {
                throw new IllegalArgumentException("Payment Term with ID " + request.getPaymentTermId() + " not found");
            }
            project.setFkWttPaymentTermId(request.getPaymentTermId());
        }
        if (request.getCurrencyId() != null) {
            if (!currencyRepository.findById(request.getCurrencyId()).isPresent()) {
                throw new IllegalArgumentException("Currency with ID " + request.getCurrencyId() + " not found");
            }
            project.setFkWttCurrencyId(request.getCurrencyId());
        }
        if (request.getProjectStatus() != null) {
            project.setProjectStatus(request.getProjectStatus());
        }
        if (request.getIsActive() != null) {
            project.setIsActive(request.getIsActive());
        }

        // Update audit fields
        Long currentUserId = securityContextUtil.getCurrentUserId();
        project.setUpdatedById(currentUserId);

        try {
            Project updatedProject = projectRepository.save(project);
            log.info("Project updated successfully with ID: {}", updatedProject.getId());
            return toResponseDTO(updatedProject);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation while updating project: {}", e.getMessage());
            throw new DuplicateProjectException("Project update failed due to constraint violation: " + e.getMessage());
        }
    }

    /**
     * Soft delete a project
     */
    public void deleteProject(Long id) {
        log.info("Soft deleting project with ID: {}", id);

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException("Project with ID " + id + " not found"));

        // Soft delete: set isDeleted = true
        project.setIsDeleted("true");

        // Update audit fields
        Long currentUserId = securityContextUtil.getCurrentUserId();
        project.setUpdatedById(currentUserId);

        projectRepository.save(project);
        log.info("Project soft deleted successfully with ID: {}", id);
    }

    /**
     * Convert entity to response DTO
     */
    private ProjectResponseDTO toResponseDTO(Project project) {
        return ProjectResponseDTO.builder()
                .id(project.getId())
                .name(project.getName())
                .purchaseOrder(project.getPurchaseOrder())
                .sowEndDate(project.getSowEndDate())
                .customerId(project.getFkWttCustomerId())
                .businessUnitId(project.getFkWttBusinessUnitId())
                .locationCity(project.getLocationCity())
                .locationCountry(project.getLocationCountry())
                .pocName(project.getPocName())
                .pocEmail(project.getPocEmail())
                .projectType(project.getProjectType())
                .paymentTermId(project.getFkWttPaymentTermId())
                .currencyId(project.getFkWttCurrencyId())
                .projectStatus(project.getProjectStatus())
                .isActive(project.getIsActive())
                .createdById(project.getCreatedById())
                .updatedById(project.getUpdatedById())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }
}
