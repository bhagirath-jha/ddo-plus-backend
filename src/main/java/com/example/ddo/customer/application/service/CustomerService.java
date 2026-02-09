package com.example.ddo.customer.application.service;

import com.example.ddo.config.SecurityContextUtil;
import com.example.ddo.customer.domain.entity.Customer;
import com.example.ddo.customer.domain.repository.CustomerRepository;
import com.example.ddo.customer.presentation.dto.CustomerCreateRequestDTO;
import com.example.ddo.customer.presentation.dto.CustomerResponseDTO;
import com.example.ddo.customer.presentation.dto.CustomerUpdateRequestDTO;
import com.example.ddo.customer.presentation.exception.CustomerNotFoundException;
import com.example.ddo.customer.presentation.exception.CustomerInUseException;
import com.example.ddo.customer.presentation.exception.DuplicateCustomerException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final SecurityContextUtil securityContextUtil;

    @Transactional(readOnly = true)
    public List<CustomerResponseDTO> getCustomers(Long id) {
        List<Customer> customers = customerRepository.findActiveCustomers(id);
        return customers.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    public CustomerResponseDTO createCustomer(CustomerCreateRequestDTO request) {
        log.info("Creating new customer with name: {}", request.getName());

        // Validate name uniqueness
        if (customerRepository.findByName(request.getName()).isPresent()) {
            throw new DuplicateCustomerException("Customer with name '" + request.getName() + "' already exists");
        }

        Long currentUserId = securityContextUtil.getCurrentUserId();

        Customer customer = Customer.builder()
                .name(request.getName())
                .description(request.getDescription())
                .pocFromSales(request.getPocFromSales())
                .isActive(true)
                .isDeleted("false") // Explicitly set for clarity (also set by @PrePersist)
                .createdById(currentUserId)
                .updatedById(currentUserId)
                .build();

        try {
            Customer savedCustomer = customerRepository.save(customer);
            log.info("Customer created successfully with ID: {}", savedCustomer.getId());
            return toResponseDTO(savedCustomer);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation while creating customer: {}", e.getMessage());
            throw new DuplicateCustomerException("Customer creation failed due to constraint violation: " + e.getMessage());
        }
    }

    public CustomerResponseDTO updateCustomer(Long id, CustomerUpdateRequestDTO request) {
        log.info("Updating customer with ID: {}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer with ID " + id + " not found"));

        // Validate name uniqueness (exclude current customer)
        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            if (customerRepository.existsByNameExcludingId(request.getName(), id)) {
                throw new DuplicateCustomerException("Customer with name '" + request.getName() + "' already exists");
            }
            customer.setName(request.getName());
        }

        if (request.getDescription() != null) {
            customer.setDescription(request.getDescription());
        }
        if (request.getPocFromSales() != null) {
            customer.setPocFromSales(request.getPocFromSales());
        }
        if (request.getIsActive() != null) {
            customer.setIsActive(request.getIsActive());
        }

        Long currentUserId = securityContextUtil.getCurrentUserId();
        customer.setUpdatedById(currentUserId);

        try {
            Customer updatedCustomer = customerRepository.save(customer);
            log.info("Customer updated successfully with ID: {}", updatedCustomer.getId());
            return toResponseDTO(updatedCustomer);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation while updating customer: {}", e.getMessage());
            throw new DuplicateCustomerException("Customer update failed due to constraint violation: " + e.getMessage());
        }
    }

    public void deleteCustomer(Long id) {
        log.info("Soft deleting customer with ID: {}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer with ID " + id + " not found"));

        // Check if customer is referenced by any project
        if (customerRepository.isReferencedByProjects(id)) {
            throw new CustomerInUseException("Cannot delete customer. It is referenced by one or more projects.");
        }

        // Soft delete: set isDeleted = true
        customer.setIsDeleted("true");

        Long currentUserId = securityContextUtil.getCurrentUserId();
        customer.setUpdatedById(currentUserId);

        customerRepository.save(customer);
        log.info("Customer soft deleted successfully with ID: {}", id);
    }

    @Transactional(readOnly = true)
    public byte[] generateImportTemplate() {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Customers");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Customer Name");
            header.createCell(1).setCellValue("Description");
            header.createCell(2).setCellValue("WTT POC from Sales");

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            log.error("Failed to generate customer import template", e);
            throw new RuntimeException("Failed to generate customer import template", e);
        }
    }

    public void importCustomers(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File must not be empty");
        }

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            int lastRowNum = sheet.getLastRowNum();

            for (int i = 1; i <= lastRowNum; i++) { // start after header
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }

                String name = getCellString(row.getCell(0));
                if (name == null || name.trim().isEmpty()) {
                    // Skip rows without a name
                    continue;
                }
                String description = getCellString(row.getCell(1));
                String pocFromSales = getCellString(row.getCell(2));

                CustomerCreateRequestDTO request = new CustomerCreateRequestDTO();
                request.setName(name.trim());
                request.setDescription(description);
                request.setPocFromSales(pocFromSales);

                // Reuse existing create logic (will enforce uniqueness, auditing, etc.)
                createCustomer(request);
            }
        } catch (DuplicateCustomerException ex) {
            // propagate business exception as-is so client gets proper 409
            throw ex;
        } catch (IOException e) {
            log.error("Failed to import customers from Excel", e);
            throw new RuntimeException("Failed to import customers from Excel", e);
        }
    }

    private String getCellString(Cell cell) {
        if (cell == null) {
            return null;
        }
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> null;
        };
    }

    private CustomerResponseDTO toResponseDTO(Customer customer) {
        return CustomerResponseDTO.builder()
                .id(customer.getId())
                .name(customer.getName())
                .description(customer.getDescription())
                .pocFromSales(customer.getPocFromSales())
                .isActive(customer.getIsActive())
                .createdById(customer.getCreatedById())
                .updatedById(customer.getUpdatedById())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }
}
