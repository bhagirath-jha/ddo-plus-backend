package com.example.ddoplus.project.service;

import com.example.ddoplus.common.exception.DuplicateProjectException;
import com.example.ddoplus.common.exception.ProjectNotFoundException;
import com.example.ddoplus.customer.repository.CustomerRepository;
import com.example.ddoplus.master.businessunit.repository.BusinessUnitRepository;
import com.example.ddoplus.master.currency.repository.CurrencyRepository;
import com.example.ddoplus.master.paymentterm.repository.PaymentTermRepository;
import com.example.ddoplus.project.dto.ProjectCreateRequestDTO;
import com.example.ddoplus.project.dto.ProjectResponseDTO;
import com.example.ddoplus.project.dto.ProjectUpdateRequestDTO;
import com.example.ddoplus.project.entity.Project;
import com.example.ddoplus.project.repository.ProjectRepository;
import com.example.ddoplus.security.principal.SecurityContextUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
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

    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjects(Long id, String projectStatus,
                                                Long customerId, Long businessUnitId) {
        List<Project> projects = projectRepository.findByFilters(id, projectStatus, customerId, businessUnitId);
        return projects.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    public ProjectResponseDTO createProject(ProjectCreateRequestDTO request) {
        log.info("Creating new project with name: {}", request.getName());

        if (projectRepository.findByName(request.getName()).isPresent()) {
            throw new DuplicateProjectException("Project with name '" + request.getName() + "' already exists");
        }

        if (request.getPurchaseOrder() != null && !request.getPurchaseOrder().trim().isEmpty()) {
            if (projectRepository.findByPurchaseOrder(request.getPurchaseOrder()).isPresent()) {
                throw new DuplicateProjectException("Project with purchase order '" + request.getPurchaseOrder() + "' already exists");
            }
        }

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

        Long currentUserId = securityContextUtil.getCurrentUserId();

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
                .isDeleted("false")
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

    public ProjectResponseDTO updateProject(Long id, ProjectUpdateRequestDTO request) {
        log.info("Updating project with ID: {}", id);

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException("Project with ID " + id + " not found"));

        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            if (projectRepository.existsByNameExcludingId(request.getName(), id)) {
                throw new DuplicateProjectException("Project with name '" + request.getName() + "' already exists");
            }
            project.setName(request.getName());
        }

        if (request.getPurchaseOrder() != null && !request.getPurchaseOrder().trim().isEmpty()) {
            if (projectRepository.existsByPurchaseOrderExcludingId(request.getPurchaseOrder(), id)) {
                throw new DuplicateProjectException("Project with purchase order '" + request.getPurchaseOrder() + "' already exists");
            }
            project.setPurchaseOrder(request.getPurchaseOrder());
        }
        if (request.getSowEndDate() != null) {
            project.setSowEndDate(request.getSowEndDate());
        }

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

    public void deleteProject(Long id) {
        log.info("Soft deleting project with ID: {}", id);

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException("Project with ID " + id + " not found"));

        project.setIsDeleted("true");
        Long currentUserId = securityContextUtil.getCurrentUserId();
        project.setUpdatedById(currentUserId);
        projectRepository.save(project);
        log.info("Project soft deleted successfully with ID: {}", id);
    }

    @Transactional(readOnly = true)
    public byte[] generateImportTemplate() {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Projects");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Project Name");
            header.createCell(1).setCellValue("Purchase Order");
            header.createCell(2).setCellValue("SOW End Date");
            header.createCell(3).setCellValue("Customer ID");
            header.createCell(4).setCellValue("Business Unit ID");
            header.createCell(5).setCellValue("Location City");
            header.createCell(6).setCellValue("Location Country");
            header.createCell(7).setCellValue("POC Name");
            header.createCell(8).setCellValue("POC Email");
            header.createCell(9).setCellValue("Project Type");
            header.createCell(10).setCellValue("Payment Term ID");
            header.createCell(11).setCellValue("Currency ID");
            header.createCell(12).setCellValue("Project Status");

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            log.error("Failed to generate project import template", e);
            throw new RuntimeException("Failed to generate project import template", e);
        }
    }

    public void importProjects(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File must not be empty");
        }

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            int lastRowNum = sheet.getLastRowNum();

            for (int i = 1; i <= lastRowNum; i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }

                String name = getCellString(row.getCell(0));
                if (name == null || name.trim().isEmpty()) {
                    continue;
                }

                Long customerId = getCellLong(row.getCell(3));
                Long businessUnitId = getCellLong(row.getCell(4));
                Long paymentTermId = getCellLong(row.getCell(10));
                Long currencyId = getCellLong(row.getCell(11));
                if (customerId == null || businessUnitId == null || paymentTermId == null || currencyId == null) {
                    throw new IllegalArgumentException("Row " + (i + 1) + ": Customer ID, Business Unit ID, Payment Term ID and Currency ID are required");
                }

                ProjectCreateRequestDTO request = new ProjectCreateRequestDTO();
                request.setName(name.trim());
                request.setPurchaseOrder(getCellString(row.getCell(1)));
                request.setSowEndDate(getCellString(row.getCell(2)));
                request.setCustomerId(customerId);
                request.setBusinessUnitId(businessUnitId);
                request.setLocationCity(requireNonBlank(getCellString(row.getCell(5)), "Location city"));
                request.setLocationCountry(requireNonBlank(getCellString(row.getCell(6)), "Location country"));
                request.setPocName(requireNonBlank(getCellString(row.getCell(7)), "POC name"));
                request.setPocEmail(requireNonBlank(getCellString(row.getCell(8)), "POC email"));
                request.setProjectType(requireNonBlank(getCellString(row.getCell(9)), "Project type"));
                request.setPaymentTermId(paymentTermId);
                request.setCurrencyId(currencyId);
                request.setProjectStatus(getCellString(row.getCell(12)));

                createProject(request);
            }
        } catch (DuplicateProjectException ex) {
            throw ex;
        } catch (IOException e) {
            log.error("Failed to import projects from Excel", e);
            throw new RuntimeException("Failed to import projects from Excel", e);
        }
    }

    private String getCellString(Cell cell) {
        if (cell == null) {
            return null;
        }
        switch (cell.getCellType()) {
            case STRING:  return cell.getStringCellValue();
            case NUMERIC: return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA: return cell.getCellFormula();
            default:      return null;
        }
    }

    private Long getCellLong(Cell cell) {
        if (cell == null) {
            return null;
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return (long) cell.getNumericCellValue();
        }
        String s = getCellString(cell);
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(s.trim().replaceFirst("\\.0$", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String requireNonBlank(String value, String field) {
        if (value != null && !value.trim().isEmpty()) {
            return value.trim();
        }
        throw new IllegalArgumentException(field + " is required");
    }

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
