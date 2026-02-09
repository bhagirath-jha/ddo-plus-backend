package com.example.ddo.projectmodule.presentation.controller;

import com.example.ddo.projectmodule.application.service.SubProjectService;
import com.example.ddo.projectmodule.presentation.dto.ProjectModuleCreateRequestDTO;
import com.example.ddo.projectmodule.presentation.dto.ProjectModuleResponseDTO;
import com.example.ddo.projectmodule.presentation.dto.ProjectModuleUpdateRequestDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/project-modules")
@RequiredArgsConstructor
public class ProjectModuleController {

    private final SubProjectService subProjectService;

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_VIEW') or hasAuthority('admin') or hasAuthority('root') or hasAuthority('ProjectManager')")
    public ResponseEntity<List<ProjectModuleResponseDTO>> getProjectModules(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) Long projectId) {

        List<ProjectModuleResponseDTO> list = subProjectService.getProjectModules(id, projectId);
        return ResponseEntity.ok(list);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PROJECT_ADD') or hasAuthority('admin') or hasAuthority('root') or hasAuthority('ProjectManager')")
    public ResponseEntity<ProjectModuleResponseDTO> createProjectModule(
            @Valid @RequestBody ProjectModuleCreateRequestDTO request) {

        ProjectModuleResponseDTO response = subProjectService.createProjectModule(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PROJECT_EDIT') or hasAuthority('admin') or hasAuthority('root') or hasAuthority('ProjectManager')")
    public ResponseEntity<ProjectModuleResponseDTO> updateProjectModule(
            @PathVariable Long id,
            @Valid @RequestBody ProjectModuleUpdateRequestDTO request) {

        ProjectModuleResponseDTO response = subProjectService.updateProjectModule(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PROJECT_EDIT') or hasAuthority('admin') or hasAuthority('root') or hasAuthority('ProjectManager')")
    public ResponseEntity<Void> deleteProjectModule(@PathVariable Long id) {
        subProjectService.deleteProjectModule(id);
        return ResponseEntity.noContent().build();
    }
}
