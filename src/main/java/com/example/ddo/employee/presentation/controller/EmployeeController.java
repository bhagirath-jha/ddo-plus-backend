package com.example.ddo.employee.presentation.controller;

import com.example.ddo.employee.application.service.EmployeeService;
import com.example.ddo.employee.presentation.dto.EmployeeResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    @PreAuthorize("hasAuthority('MASTER_VIEW') or hasAuthority('PROJECT_VIEW') or hasAuthority('admin') or hasAuthority('root') or hasAuthority('ProjectManager')")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployees(
            @RequestParam(required = false) Long id) {

        List<EmployeeResponseDTO> list = employeeService.getEmployees(id);
        return ResponseEntity.ok(list);
    }
}
