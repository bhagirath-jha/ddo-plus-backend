package com.example.ddo.project.presentation.controller;

import com.example.ddo.project.application.service.ProjectService;
import com.example.ddo.project.presentation.dto.ProjectCreateRequestDTO;
import com.example.ddo.project.presentation.dto.ProjectResponseDTO;
import com.example.ddo.project.presentation.dto.ProjectUpdateRequestDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    /**
     * GET /api/projects
     * Fetch projects with optional filters
     * If id is present, returns list with single project
     * Automatically excludes soft-deleted projects (isActive = false)
     */
    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_VIEW') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<List<ProjectResponseDTO>> getProjects(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String projectStatus,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long businessUnitId) {
        
        List<ProjectResponseDTO> projects = projectService.getProjects(
                id, projectStatus, customerId, businessUnitId);
        return ResponseEntity.ok(projects);
    }

    /**
     * POST /api/projects
     * Create a new project
     */
    @PostMapping
    @PreAuthorize("hasAuthority('PROJECT_ADD') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<ProjectResponseDTO> createProject(
            @Valid @RequestBody ProjectCreateRequestDTO request) {
        
        ProjectResponseDTO response = projectService.createProject(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * PUT /api/projects/{id}
     * Update an existing project
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PROJECT_EDIT') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<ProjectResponseDTO> updateProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectUpdateRequestDTO request) {
        
        ProjectResponseDTO response = projectService.updateProject(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/projects/{id}
     * Soft delete a project
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PROJECT_EDIT') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/import/template")
    @PreAuthorize("hasAuthority('PROJECT_ADD') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<Resource> downloadImportTemplate() {
        byte[] bytes = projectService.generateImportTemplate();
        ByteArrayResource resource = new ByteArrayResource(bytes);
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=projects_import_template.xlsx");
        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(bytes.length)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(resource);
    }

    @PostMapping("/import")
    @PreAuthorize("hasAuthority('PROJECT_ADD') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<Void> importProjects(@RequestParam("file") MultipartFile file) {
        projectService.importProjects(file);
        return ResponseEntity.ok().build();
    }
}
