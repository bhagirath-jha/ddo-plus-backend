package com.example.ddo.projectresource.presentation.controller;

import com.example.ddo.projectresource.application.service.ProjectResourceService;
import com.example.ddo.projectresource.presentation.dto.ProjectResourceCreateRequestDTO;
import com.example.ddo.projectresource.presentation.dto.ProjectResourceResponseDTO;
import com.example.ddo.projectresource.presentation.dto.ProjectResourceUpdateRequestDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/project-resources")
@RequiredArgsConstructor
public class ProjectResourceController {

    private final ProjectResourceService projectResourceService;

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_VIEW') or hasAuthority('MASTER_VIEW') or hasAuthority('admin') or hasAuthority('root') or hasAuthority('ProjectManager')")
    public ResponseEntity<List<ProjectResourceResponseDTO>> getProjectResources(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String isActive,
            @RequestParam(required = false) Long subProjectId) {

        List<ProjectResourceResponseDTO> list =
                projectResourceService.getProjectResources(id, projectId, employeeId, isActive, subProjectId);
        return ResponseEntity.ok(list);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PROJECT_ADD') or hasAuthority('MASTER_ADD') or hasAuthority('admin') or hasAuthority('root') or hasAuthority('ProjectManager')")
    public ResponseEntity<ProjectResourceResponseDTO> createProjectResource(
            @Valid @RequestBody ProjectResourceCreateRequestDTO request) {

        ProjectResourceResponseDTO response = projectResourceService.createProjectResource(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PROJECT_EDIT') or hasAuthority('MASTER_EDIT') or hasAuthority('admin') or hasAuthority('root') or hasAuthority('ProjectManager')")
    public ResponseEntity<ProjectResourceResponseDTO> updateProjectResource(
            @PathVariable Long id,
            @Valid @RequestBody ProjectResourceUpdateRequestDTO request) {

        ProjectResourceResponseDTO response = projectResourceService.updateProjectResource(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PROJECT_EDIT') or hasAuthority('MASTER_EDIT') or hasAuthority('admin') or hasAuthority('root') or hasAuthority('ProjectManager')")
    public ResponseEntity<Void> deleteProjectResource(@PathVariable Long id) {
        projectResourceService.deleteProjectResource(id);
        return ResponseEntity.noContent().build();
    }
}
