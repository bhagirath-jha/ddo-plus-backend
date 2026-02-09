package com.example.ddo.customer.presentation.controller;

import com.example.ddo.customer.application.service.CustomerService;
import com.example.ddo.customer.presentation.dto.CustomerCreateRequestDTO;
import com.example.ddo.customer.presentation.dto.CustomerResponseDTO;
import com.example.ddo.customer.presentation.dto.CustomerUpdateRequestDTO;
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
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    @PreAuthorize("hasAuthority('MASTER_VIEW') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<List<CustomerResponseDTO>> getCustomers(
            @RequestParam(required = false) Long id) {
        
        List<CustomerResponseDTO> customers = customerService.getCustomers(id);
        return ResponseEntity.ok(customers);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('MASTER_ADD') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<CustomerResponseDTO> createCustomer(
            @Valid @RequestBody CustomerCreateRequestDTO request) {
        
        CustomerResponseDTO response = customerService.createCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MASTER_EDIT') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<CustomerResponseDTO> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerUpdateRequestDTO request) {
        
        CustomerResponseDTO response = customerService.updateCustomer(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('MASTER_EDIT') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/import/template")
    @PreAuthorize("hasAuthority('MASTER_ADD') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<Resource> downloadImportTemplate() {
        byte[] bytes = customerService.generateImportTemplate();
        ByteArrayResource resource = new ByteArrayResource(bytes);

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=customers_import_template.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(bytes.length)
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(resource);
    }

    @PostMapping("/import")
    @PreAuthorize("hasAuthority('MASTER_ADD') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<Void> importCustomers(@RequestParam("file") MultipartFile file) {
        customerService.importCustomers(file);
        return ResponseEntity.ok().build();
    }
}
