package com.example.ddo.resourceallocationrequest.presentation.controller;

import com.example.ddo.resourceallocationrequest.application.service.ResourceAllocationRequestService;
import com.example.ddo.resourceallocationrequest.presentation.dto.ResourceAllocationRequestCreateRequestDTO;
import com.example.ddo.resourceallocationrequest.presentation.dto.ResourceAllocationRequestResponseDTO;
import com.example.ddo.resourceallocationrequest.presentation.dto.ResourceAllocationRequestUpdateRequestDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resource-allocation-requests")
@RequiredArgsConstructor
public class ResourceAllocationRequestController {

    private final ResourceAllocationRequestService resourceAllocationRequestService;

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_VIEW') or hasAuthority('MASTER_VIEW') or hasAuthority('admin') or hasAuthority('root') or hasAuthority('ProjectManager')")
    public ResponseEntity<List<ResourceAllocationRequestResponseDTO>> getResourceAllocationRequests(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String requestStatus) {

        List<ResourceAllocationRequestResponseDTO> list =
                resourceAllocationRequestService.getResourceAllocationRequests(id, projectId, employeeId, requestStatus);
        return ResponseEntity.ok(list);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PROJECT_ADD') or hasAuthority('MASTER_ADD') or hasAuthority('admin') or hasAuthority('root') or hasAuthority('ProjectManager')")
    public ResponseEntity<ResourceAllocationRequestResponseDTO> createResourceAllocationRequest(
            @Valid @RequestBody ResourceAllocationRequestCreateRequestDTO request) {

        ResourceAllocationRequestResponseDTO response =
                resourceAllocationRequestService.createResourceAllocationRequest(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PROJECT_EDIT') or hasAuthority('MASTER_EDIT') or hasAuthority('admin') or hasAuthority('root') or hasAuthority('ProjectManager')")
    public ResponseEntity<ResourceAllocationRequestResponseDTO> updateResourceAllocationRequest(
            @PathVariable Long id,
            @Valid @RequestBody ResourceAllocationRequestUpdateRequestDTO request) {

        ResourceAllocationRequestResponseDTO response =
                resourceAllocationRequestService.updateResourceAllocationRequest(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PROJECT_EDIT') or hasAuthority('MASTER_EDIT') or hasAuthority('admin') or hasAuthority('root') or hasAuthority('ProjectManager')")
    public ResponseEntity<Void> deleteResourceAllocationRequest(@PathVariable Long id) {
        resourceAllocationRequestService.deleteResourceAllocationRequest(id);
        return ResponseEntity.noContent().build();
    }
}
