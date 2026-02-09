package com.example.ddo.resourceallocationrequest.application.service;

import com.example.ddo.config.SecurityContextUtil;
import com.example.ddo.resourceallocationrequest.domain.entity.ResourceAllocationRequest;
import com.example.ddo.resourceallocationrequest.domain.repository.ResourceAllocationRequestRepository;
import com.example.ddo.resourceallocationrequest.presentation.dto.ResourceAllocationRequestCreateRequestDTO;
import com.example.ddo.resourceallocationrequest.presentation.dto.ResourceAllocationRequestResponseDTO;
import com.example.ddo.resourceallocationrequest.presentation.dto.ResourceAllocationRequestUpdateRequestDTO;
import com.example.ddo.resourceallocationrequest.presentation.exception.ResourceAllocationRequestNotFoundException;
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
public class ResourceAllocationRequestService {

    private final ResourceAllocationRequestRepository repository;
    private final SecurityContextUtil securityContextUtil;

    @Transactional(readOnly = true)
    public List<ResourceAllocationRequestResponseDTO> getResourceAllocationRequests(
            Long id, Long projectId, Long employeeId, String requestStatus) {
        List<ResourceAllocationRequest> list = repository.findByFilters(id, projectId, employeeId, requestStatus);
        return list.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    public ResourceAllocationRequestResponseDTO createResourceAllocationRequest(
            ResourceAllocationRequestCreateRequestDTO request) {
        log.info("Creating resource allocation request for project: {}, employee: {}",
                request.getFkWttProjectId(), request.getFkWttEmployeeId());

        Long currentUserId = securityContextUtil.getCurrentUserId();

        ResourceAllocationRequest entity = ResourceAllocationRequest.builder()
                .fkWttProjectId(request.getFkWttProjectId())
                .fkWttEmployeeId(request.getFkWttEmployeeId())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .allocPercent(request.getAllocPercent())
                .requestStatus(request.getRequestStatus() != null ? request.getRequestStatus() : "Pending")
                .requestStatusComment(request.getRequestStatusComment())
                .requestedTo(request.getRequestedTo())
                .fkWttResourceAllocationRequestId(request.getFkWttResourceAllocationRequestId())
                .resource(request.getResource() != null ? request.getResource() : "true")
                .fkWttProjectRolesId(request.getFkWttProjectRolesId())
                .fkRmId(request.getFkRmId())
                .fkRequestedBy(request.getFkRequestedBy())
                .stDate(request.getStDate())
                .sendAllocationEmail(request.getSendAllocationEmail() != null ? request.getSendAllocationEmail() : "Yes")
                .fkWttSubProjectId(request.getFkWttSubProjectId())
                .sort(request.getSort())
                .createdById(currentUserId)
                .updatedById(currentUserId)
                .build();

        try {
            ResourceAllocationRequest saved = repository.save(entity);
            log.info("Resource allocation request created with ID: {}", saved.getId());
            return toResponseDTO(saved);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation creating resource allocation request: {}", e.getMessage());
            throw new RuntimeException("Resource allocation request creation failed: " + e.getMessage());
        }
    }

    public ResourceAllocationRequestResponseDTO updateResourceAllocationRequest(
            Long id, ResourceAllocationRequestUpdateRequestDTO request) {
        log.info("Updating resource allocation request ID: {}", id);

        ResourceAllocationRequest entity = repository.findById(id)
                .orElseThrow(() -> new ResourceAllocationRequestNotFoundException(
                        "Resource allocation request with ID " + id + " not found"));

        if (request.getFkWttProjectId() != null) entity.setFkWttProjectId(request.getFkWttProjectId());
        if (request.getFkWttEmployeeId() != null) entity.setFkWttEmployeeId(request.getFkWttEmployeeId());
        if (request.getStartDate() != null) entity.setStartDate(request.getStartDate());
        if (request.getEndDate() != null) entity.setEndDate(request.getEndDate());
        if (request.getAllocPercent() != null) entity.setAllocPercent(request.getAllocPercent());
        if (request.getRequestStatus() != null) entity.setRequestStatus(request.getRequestStatus());
        if (request.getRequestStatusComment() != null) entity.setRequestStatusComment(request.getRequestStatusComment());
        if (request.getRequestedTo() != null) entity.setRequestedTo(request.getRequestedTo());
        if (request.getFkWttResourceAllocationRequestId() != null)
            entity.setFkWttResourceAllocationRequestId(request.getFkWttResourceAllocationRequestId());
        if (request.getResource() != null) entity.setResource(request.getResource());
        if (request.getFkWttProjectRolesId() != null) entity.setFkWttProjectRolesId(request.getFkWttProjectRolesId());
        if (request.getFkRmId() != null) entity.setFkRmId(request.getFkRmId());
        if (request.getFkRequestedBy() != null) entity.setFkRequestedBy(request.getFkRequestedBy());
        if (request.getStDate() != null) entity.setStDate(request.getStDate());
        if (request.getSendAllocationEmail() != null) entity.setSendAllocationEmail(request.getSendAllocationEmail());
        if (request.getFkWttSubProjectId() != null) entity.setFkWttSubProjectId(request.getFkWttSubProjectId());
        if (request.getSort() != null) entity.setSort(request.getSort());

        entity.setUpdatedById(securityContextUtil.getCurrentUserId());

        try {
            ResourceAllocationRequest updated = repository.save(entity);
            log.info("Resource allocation request updated with ID: {}", updated.getId());
            return toResponseDTO(updated);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation updating resource allocation request: {}", e.getMessage());
            throw new RuntimeException("Resource allocation request update failed: " + e.getMessage());
        }
    }

    public void deleteResourceAllocationRequest(Long id) {
        log.info("Deleting resource allocation request ID: {}", id);

        ResourceAllocationRequest entity = repository.findById(id)
                .orElseThrow(() -> new ResourceAllocationRequestNotFoundException(
                        "Resource allocation request with ID " + id + " not found"));

        repository.delete(entity);
        log.info("Resource allocation request deleted with ID: {}", id);
    }

    private ResourceAllocationRequestResponseDTO toResponseDTO(ResourceAllocationRequest r) {
        return ResourceAllocationRequestResponseDTO.builder()
                .id(r.getId())
                .fkWttProjectId(r.getFkWttProjectId())
                .fkWttEmployeeId(r.getFkWttEmployeeId())
                .startDate(r.getStartDate())
                .endDate(r.getEndDate())
                .allocPercent(r.getAllocPercent())
                .requestStatus(r.getRequestStatus())
                .requestStatusComment(r.getRequestStatusComment())
                .requestedTo(r.getRequestedTo())
                .fkWttResourceAllocationRequestId(r.getFkWttResourceAllocationRequestId())
                .resource(r.getResource())
                .fkWttProjectRolesId(r.getFkWttProjectRolesId())
                .fkRmId(r.getFkRmId())
                .fkRequestedBy(r.getFkRequestedBy())
                .stDate(r.getStDate())
                .sendAllocationEmail(r.getSendAllocationEmail())
                .fkWttSubProjectId(r.getFkWttSubProjectId())
                .sort(r.getSort())
                .createdById(r.getCreatedById())
                .updatedById(r.getUpdatedById())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }
}
