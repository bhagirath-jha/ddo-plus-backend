package com.example.ddoplus.master.projectrole.controller;

import com.example.ddoplus.master.projectrole.dto.ProjectRoleCreateRequestDTO;
import com.example.ddoplus.master.projectrole.dto.ProjectRoleResponseDTO;
import com.example.ddoplus.master.projectrole.dto.ProjectRoleUpdateRequestDTO;
import com.example.ddoplus.master.projectrole.service.ProjectRoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/project-roles")
@RequiredArgsConstructor
public class ProjectRoleController {

    private final ProjectRoleService projectRoleService;

    @GetMapping
    @PreAuthorize("hasAuthority('MASTER_VIEW') or hasAuthority('PROJECT_VIEW') or hasAuthority('admin') or hasAuthority('root') or hasAuthority('ProjectManager')")
    public ResponseEntity<List<ProjectRoleResponseDTO>> getProjectRoles(
            @RequestParam(required = false) Long id) {

        List<ProjectRoleResponseDTO> list = projectRoleService.getProjectRoles(id);
        return ResponseEntity.ok(list);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('MASTER_ADD') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<ProjectRoleResponseDTO> createProjectRole(
            @Valid @RequestBody ProjectRoleCreateRequestDTO request) {

        ProjectRoleResponseDTO response = projectRoleService.createProjectRole(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MASTER_EDIT') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<ProjectRoleResponseDTO> updateProjectRole(
            @PathVariable Long id,
            @Valid @RequestBody ProjectRoleUpdateRequestDTO request) {

        ProjectRoleResponseDTO response = projectRoleService.updateProjectRole(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('MASTER_EDIT') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<Void> deleteProjectRole(@PathVariable Long id) {
        projectRoleService.deleteProjectRole(id);
        return ResponseEntity.noContent().build();
    }
}
