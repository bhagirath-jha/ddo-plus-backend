package com.example.ddo.businessunit.presentation.controller;

import com.example.ddo.businessunit.application.service.BusinessUnitService;
import com.example.ddo.businessunit.presentation.dto.BusinessUnitCreateRequestDTO;
import com.example.ddo.businessunit.presentation.dto.BusinessUnitResponseDTO;
import com.example.ddo.businessunit.presentation.dto.BusinessUnitUpdateRequestDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/business-units")
@RequiredArgsConstructor
public class BusinessUnitController {

    private final BusinessUnitService businessUnitService;

    @GetMapping
    @PreAuthorize("hasAuthority('MASTER_VIEW') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<List<BusinessUnitResponseDTO>> getBusinessUnits(
            @RequestParam(required = false) Long id) {
        
        List<BusinessUnitResponseDTO> businessUnits = businessUnitService.getBusinessUnits(id);
        return ResponseEntity.ok(businessUnits);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('MASTER_ADD') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<BusinessUnitResponseDTO> createBusinessUnit(
            @Valid @RequestBody BusinessUnitCreateRequestDTO request) {
        
        BusinessUnitResponseDTO response = businessUnitService.createBusinessUnit(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MASTER_EDIT') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<BusinessUnitResponseDTO> updateBusinessUnit(
            @PathVariable Long id,
            @Valid @RequestBody BusinessUnitUpdateRequestDTO request) {
        
        BusinessUnitResponseDTO response = businessUnitService.updateBusinessUnit(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('MASTER_EDIT') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<Void> deleteBusinessUnit(@PathVariable Long id) {
        businessUnitService.deleteBusinessUnit(id);
        return ResponseEntity.ok().build();
    }
}
