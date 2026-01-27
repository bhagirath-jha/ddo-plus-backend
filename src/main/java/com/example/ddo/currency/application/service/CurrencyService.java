package com.example.ddo.currency.application.service;

import com.example.ddo.config.SecurityContextUtil;
import com.example.ddo.currency.domain.entity.Currency;
import com.example.ddo.currency.domain.repository.CurrencyRepository;
import com.example.ddo.currency.presentation.dto.CurrencyCreateRequestDTO;
import com.example.ddo.currency.presentation.dto.CurrencyResponseDTO;
import com.example.ddo.currency.presentation.dto.CurrencyUpdateRequestDTO;
import com.example.ddo.currency.presentation.exception.CurrencyNotFoundException;
import com.example.ddo.currency.presentation.exception.CurrencyInUseException;
import com.example.ddo.currency.presentation.exception.DuplicateCurrencyException;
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
public class CurrencyService {

    private final CurrencyRepository currencyRepository;
    private final SecurityContextUtil securityContextUtil;

    @Transactional(readOnly = true)
    public List<CurrencyResponseDTO> getCurrencies(Long id) {
        List<Currency> currencies = currencyRepository.findActiveCurrencies(id);
        return currencies.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    public CurrencyResponseDTO createCurrency(CurrencyCreateRequestDTO request) {
        log.info("Creating new currency with name: {}", request.getName());

        // Validate name uniqueness
        if (currencyRepository.findByName(request.getName()).isPresent()) {
            throw new DuplicateCurrencyException("Currency with name '" + request.getName() + "' already exists");
        }

        // Validate INR Equivalent > 0
        if (request.getInrEquivalent() == null || request.getInrEquivalent().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("INR Equivalent must be greater than 0");
        }

        Long currentUserId = securityContextUtil.getCurrentUserId();

        Currency currency = Currency.builder()
                .name(request.getName())
                .symbol(request.getSymbol())
                .inrEquivalent(request.getInrEquivalent())
                .isActive("true")
                .isDeleted("false") // Explicitly set for clarity (also set by @PrePersist)
                .createdById(currentUserId)
                .updatedById(currentUserId)
                .build();

        try {
            Currency savedCurrency = currencyRepository.save(currency);
            log.info("Currency created successfully with ID: {}", savedCurrency.getId());
            return toResponseDTO(savedCurrency);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation while creating currency: {}", e.getMessage());
            throw new DuplicateCurrencyException("Currency creation failed due to constraint violation: " + e.getMessage());
        }
    }

    public CurrencyResponseDTO updateCurrency(Long id, CurrencyUpdateRequestDTO request) {
        log.info("Updating currency with ID: {}", id);

        Currency currency = currencyRepository.findById(id)
                .orElseThrow(() -> new CurrencyNotFoundException("Currency with ID " + id + " not found"));

        // Validate name uniqueness (exclude current currency)
        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            if (currencyRepository.existsByNameExcludingId(request.getName(), id)) {
                throw new DuplicateCurrencyException("Currency with name '" + request.getName() + "' already exists");
            }
            currency.setName(request.getName());
        }

        if (request.getSymbol() != null) {
            currency.setSymbol(request.getSymbol());
        }
        if (request.getInrEquivalent() != null) {
            if (request.getInrEquivalent().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("INR Equivalent must be greater than 0");
            }
            currency.setInrEquivalent(request.getInrEquivalent());
        }
        if (request.getIsActive() != null) {
            currency.setIsActive(request.getIsActive());
        }

        Long currentUserId = securityContextUtil.getCurrentUserId();
        currency.setUpdatedById(currentUserId);

        try {
            Currency updatedCurrency = currencyRepository.save(currency);
            log.info("Currency updated successfully with ID: {}", updatedCurrency.getId());
            return toResponseDTO(updatedCurrency);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation while updating currency: {}", e.getMessage());
            throw new DuplicateCurrencyException("Currency update failed due to constraint violation: " + e.getMessage());
        }
    }

    public void deleteCurrency(Long id) {
        log.info("Soft deleting currency with ID: {}", id);

        Currency currency = currencyRepository.findById(id)
                .orElseThrow(() -> new CurrencyNotFoundException("Currency with ID " + id + " not found"));

        // Check if currency is referenced by any project
        if (currencyRepository.isReferencedByProjects(id)) {
            throw new CurrencyInUseException("Cannot delete currency. It is referenced by one or more projects.");
        }

        // Soft delete: set isDeleted = "true"
        currency.setIsDeleted("true");

        Long currentUserId = securityContextUtil.getCurrentUserId();
        currency.setUpdatedById(currentUserId);

        currencyRepository.save(currency);
        log.info("Currency soft deleted successfully with ID: {}", id);
    }

    private CurrencyResponseDTO toResponseDTO(Currency currency) {
        return CurrencyResponseDTO.builder()
                .id(currency.getId())
                .name(currency.getName())
                .symbol(currency.getSymbol())
                .inrEquivalent(currency.getInrEquivalent())
                .isActive(currency.getIsActive())
                .createdById(currency.getCreatedById())
                .updatedById(currency.getUpdatedById())
                .createdAt(currency.getCreatedAt())
                .updatedAt(currency.getUpdatedAt())
                .build();
    }
}
