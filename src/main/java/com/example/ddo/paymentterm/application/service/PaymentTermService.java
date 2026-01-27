package com.example.ddo.paymentterm.application.service;

import com.example.ddo.config.SecurityContextUtil;
import com.example.ddo.paymentterm.domain.entity.PaymentTerm;
import com.example.ddo.paymentterm.domain.repository.PaymentTermRepository;
import com.example.ddo.paymentterm.presentation.dto.PaymentTermCreateRequestDTO;
import com.example.ddo.paymentterm.presentation.dto.PaymentTermResponseDTO;
import com.example.ddo.paymentterm.presentation.dto.PaymentTermUpdateRequestDTO;
import com.example.ddo.paymentterm.presentation.exception.PaymentTermNotFoundException;
import com.example.ddo.paymentterm.presentation.exception.PaymentTermInUseException;
import com.example.ddo.paymentterm.presentation.exception.DuplicatePaymentTermException;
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
public class PaymentTermService {

    private final PaymentTermRepository paymentTermRepository;
    private final SecurityContextUtil securityContextUtil;

    @Transactional(readOnly = true)
    public List<PaymentTermResponseDTO> getPaymentTerms(Long id) {
        List<PaymentTerm> paymentTerms = paymentTermRepository.findAllPaymentTerms(id);
        return paymentTerms.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    public PaymentTermResponseDTO createPaymentTerm(PaymentTermCreateRequestDTO request) {
        log.info("Creating new payment term with name: {}", request.getName());

        // Validate name uniqueness
        if (paymentTermRepository.findByName(request.getName()).isPresent()) {
            throw new DuplicatePaymentTermException("Payment Term with name '" + request.getName() + "' already exists");
        }

        Long currentUserId = securityContextUtil.getCurrentUserId();

        PaymentTerm paymentTerm = PaymentTerm.builder()
                .name(request.getName())
                .description(request.getDescription())
                .isDeleted("false") // Explicitly set for clarity (also set by @PrePersist)
                .createdById(currentUserId)
                .updatedById(currentUserId)
                .build();

        try {
            PaymentTerm savedPaymentTerm = paymentTermRepository.save(paymentTerm);
            log.info("Payment Term created successfully with ID: {}", savedPaymentTerm.getId());
            return toResponseDTO(savedPaymentTerm);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation while creating payment term: {}", e.getMessage());
            throw new DuplicatePaymentTermException("Payment Term creation failed due to constraint violation: " + e.getMessage());
        }
    }

    public PaymentTermResponseDTO updatePaymentTerm(Long id, PaymentTermUpdateRequestDTO request) {
        log.info("Updating payment term with ID: {}", id);

        PaymentTerm paymentTerm = paymentTermRepository.findById(id)
                .orElseThrow(() -> new PaymentTermNotFoundException("Payment Term with ID " + id + " not found"));

        // Validate name uniqueness (exclude current payment term)
        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            if (paymentTermRepository.existsByNameExcludingId(request.getName(), id)) {
                throw new DuplicatePaymentTermException("Payment Term with name '" + request.getName() + "' already exists");
            }
            paymentTerm.setName(request.getName());
        }

        if (request.getDescription() != null) {
            paymentTerm.setDescription(request.getDescription());
        }

        Long currentUserId = securityContextUtil.getCurrentUserId();
        paymentTerm.setUpdatedById(currentUserId);

        try {
            PaymentTerm updatedPaymentTerm = paymentTermRepository.save(paymentTerm);
            log.info("Payment Term updated successfully with ID: {}", updatedPaymentTerm.getId());
            return toResponseDTO(updatedPaymentTerm);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation while updating payment term: {}", e.getMessage());
            throw new DuplicatePaymentTermException("Payment Term update failed due to constraint violation: " + e.getMessage());
        }
    }

    public void deletePaymentTerm(Long id) {
        log.info("Soft deleting payment term with ID: {}", id);

        PaymentTerm paymentTerm = paymentTermRepository.findById(id)
                .orElseThrow(() -> new PaymentTermNotFoundException("Payment Term with ID " + id + " not found"));

        // Check if payment term is referenced by any project
        if (paymentTermRepository.isReferencedByProjects(id)) {
            throw new PaymentTermInUseException("Cannot delete payment term. It is referenced by one or more projects.");
        }

        // Soft delete: set isDeleted = "true"
        paymentTerm.setIsDeleted("true");

        Long currentUserId = securityContextUtil.getCurrentUserId();
        paymentTerm.setUpdatedById(currentUserId);

        paymentTermRepository.save(paymentTerm);
        log.info("Payment Term soft deleted successfully with ID: {}", id);
    }

    private PaymentTermResponseDTO toResponseDTO(PaymentTerm paymentTerm) {
        return PaymentTermResponseDTO.builder()
                .id(paymentTerm.getId())
                .name(paymentTerm.getName())
                .description(paymentTerm.getDescription())
                .createdById(paymentTerm.getCreatedById())
                .updatedById(paymentTerm.getUpdatedById())
                .createdAt(paymentTerm.getCreatedAt())
                .updatedAt(paymentTerm.getUpdatedAt())
                .build();
    }
}
