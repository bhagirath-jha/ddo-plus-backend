package com.example.ddoplus.master.businessunit.service;

import com.example.ddoplus.common.exception.BusinessUnitInUseException;
import com.example.ddoplus.common.exception.BusinessUnitNotFoundException;
import com.example.ddoplus.common.exception.DuplicateBusinessUnitException;
import com.example.ddoplus.master.businessunit.dto.BusinessUnitCreateRequestDTO;
import com.example.ddoplus.master.businessunit.dto.BusinessUnitResponseDTO;
import com.example.ddoplus.master.businessunit.dto.BusinessUnitUpdateRequestDTO;
import com.example.ddoplus.master.businessunit.entity.BusinessUnit;
import com.example.ddoplus.master.businessunit.repository.BusinessUnitRepository;
import com.example.ddoplus.security.principal.SecurityContextUtil;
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
public class BusinessUnitService {

    private final BusinessUnitRepository businessUnitRepository;
    private final SecurityContextUtil securityContextUtil;

    @Transactional(readOnly = true)
    public List<BusinessUnitResponseDTO> getBusinessUnits(Long id) {
        List<BusinessUnit> businessUnits = businessUnitRepository.findActiveBusinessUnits(id);
        return businessUnits.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    public BusinessUnitResponseDTO createBusinessUnit(BusinessUnitCreateRequestDTO request) {
        log.info("Creating new business unit with name: {}", request.getName());

        if (businessUnitRepository.findByName(request.getName()).isPresent()) {
            throw new DuplicateBusinessUnitException("Business Unit with name '" + request.getName() + "' already exists");
        }

        Long currentUserId = securityContextUtil.getCurrentUserId();

        BusinessUnit businessUnit = BusinessUnit.builder()
                .name(request.getName())
                .buOwner(request.getBuOwner())
                .fkWttEmployeeId(request.getEmployeeId())
                .fkWttBuSponsorEmployee(request.getBuSponsorEmployeeId())
                .isActive(true)
                .isDeleted("false")
                .createdById(currentUserId)
                .updatedById(currentUserId)
                .build();

        try {
            BusinessUnit savedBusinessUnit = businessUnitRepository.save(businessUnit);
            log.info("Business Unit created successfully with ID: {}", savedBusinessUnit.getId());
            return toResponseDTO(savedBusinessUnit);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation while creating business unit: {}", e.getMessage());
            throw new DuplicateBusinessUnitException("Business Unit creation failed due to constraint violation: " + e.getMessage());
        }
    }

    public BusinessUnitResponseDTO updateBusinessUnit(Long id, BusinessUnitUpdateRequestDTO request) {
        log.info("Updating business unit with ID: {}", id);

        BusinessUnit businessUnit = businessUnitRepository.findById(id)
                .orElseThrow(() -> new BusinessUnitNotFoundException("Business Unit with ID " + id + " not found"));

        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            if (businessUnitRepository.existsByNameExcludingId(request.getName(), id)) {
                throw new DuplicateBusinessUnitException("Business Unit with name '" + request.getName() + "' already exists");
            }
            businessUnit.setName(request.getName());
        }

        if (request.getBuOwner() != null) {
            businessUnit.setBuOwner(request.getBuOwner());
        }
        if (request.getEmployeeId() != null) {
            businessUnit.setFkWttEmployeeId(request.getEmployeeId());
        }
        if (request.getBuSponsorEmployeeId() != null) {
            businessUnit.setFkWttBuSponsorEmployee(request.getBuSponsorEmployeeId());
        }
        if (request.getIsActive() != null) {
            businessUnit.setIsActive(request.getIsActive());
        }

        Long currentUserId = securityContextUtil.getCurrentUserId();
        businessUnit.setUpdatedById(currentUserId);

        try {
            BusinessUnit updatedBusinessUnit = businessUnitRepository.save(businessUnit);
            log.info("Business Unit updated successfully with ID: {}", updatedBusinessUnit.getId());
            return toResponseDTO(updatedBusinessUnit);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation while updating business unit: {}", e.getMessage());
            throw new DuplicateBusinessUnitException("Business Unit update failed due to constraint violation: " + e.getMessage());
        }
    }

    public void deleteBusinessUnit(Long id) {
        log.info("Soft deleting business unit with ID: {}", id);

        BusinessUnit businessUnit = businessUnitRepository.findById(id)
                .orElseThrow(() -> new BusinessUnitNotFoundException("Business Unit with ID " + id + " not found"));

        if (businessUnitRepository.isReferencedByProjects(id)) {
            throw new BusinessUnitInUseException("Cannot delete business unit. It is referenced by one or more projects.");
        }

        businessUnit.setIsDeleted("true");
        Long currentUserId = securityContextUtil.getCurrentUserId();
        businessUnit.setUpdatedById(currentUserId);
        businessUnitRepository.save(businessUnit);
        log.info("Business Unit soft deleted successfully with ID: {}", id);
    }

    private BusinessUnitResponseDTO toResponseDTO(BusinessUnit businessUnit) {
        return BusinessUnitResponseDTO.builder()
                .id(businessUnit.getId())
                .name(businessUnit.getName())
                .buOwner(businessUnit.getBuOwner())
                .employeeId(businessUnit.getFkWttEmployeeId())
                .buSponsorEmployeeId(businessUnit.getFkWttBuSponsorEmployee())
                .isActive(businessUnit.getIsActive())
                .createdById(businessUnit.getCreatedById())
                .updatedById(businessUnit.getUpdatedById())
                .createdAt(businessUnit.getCreatedAt())
                .updatedAt(businessUnit.getUpdatedAt())
                .build();
    }
}
