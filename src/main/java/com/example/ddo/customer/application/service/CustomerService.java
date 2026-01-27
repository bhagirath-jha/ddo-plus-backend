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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
