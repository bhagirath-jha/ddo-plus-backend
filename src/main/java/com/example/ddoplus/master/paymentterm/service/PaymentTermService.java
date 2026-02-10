package com.example.ddoplus.master.paymentterm.service;

import com.example.ddoplus.common.exception.DuplicatePaymentTermException;
import com.example.ddoplus.common.exception.PaymentTermInUseException;
import com.example.ddoplus.common.exception.PaymentTermNotFoundException;
import com.example.ddoplus.master.paymentterm.dto.PaymentTermCreateRequestDTO;
import com.example.ddoplus.master.paymentterm.dto.PaymentTermResponseDTO;
import com.example.ddoplus.master.paymentterm.dto.PaymentTermUpdateRequestDTO;
import com.example.ddoplus.master.paymentterm.entity.PaymentTerm;
import com.example.ddoplus.master.paymentterm.repository.PaymentTermRepository;
import com.example.ddoplus.security.principal.SecurityContextUtil;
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

        if (paymentTermRepository.findByName(request.getName()).isPresent()) {
            throw new DuplicatePaymentTermException("Payment Term with name '" + request.getName() + "' already exists");
        }

        Long currentUserId = securityContextUtil.getCurrentUserId();

        PaymentTerm paymentTerm = PaymentTerm.builder()
                .name(request.getName())
                .description(request.getDescription())
                .isDeleted("false")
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

        if (paymentTermRepository.isReferencedByProjects(id)) {
            throw new PaymentTermInUseException("Cannot delete payment term. It is referenced by one or more projects.");
        }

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
