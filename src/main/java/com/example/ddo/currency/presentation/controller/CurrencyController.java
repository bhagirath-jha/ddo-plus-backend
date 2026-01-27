package com.example.ddo.currency.presentation.controller;

import com.example.ddo.currency.application.service.CurrencyService;
import com.example.ddo.currency.presentation.dto.CurrencyCreateRequestDTO;
import com.example.ddo.currency.presentation.dto.CurrencyResponseDTO;
import com.example.ddo.currency.presentation.dto.CurrencyUpdateRequestDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/currencies")
@RequiredArgsConstructor
public class CurrencyController {

    private final CurrencyService currencyService;

    @GetMapping
    @PreAuthorize("hasAuthority('MASTER_VIEW') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<List<CurrencyResponseDTO>> getCurrencies(
            @RequestParam(required = false) Long id) {
        
        List<CurrencyResponseDTO> currencies = currencyService.getCurrencies(id);
        return ResponseEntity.ok(currencies);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('MASTER_ADD') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<CurrencyResponseDTO> createCurrency(
            @Valid @RequestBody CurrencyCreateRequestDTO request) {
        
        CurrencyResponseDTO response = currencyService.createCurrency(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MASTER_EDIT') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<CurrencyResponseDTO> updateCurrency(
            @PathVariable Long id,
            @Valid @RequestBody CurrencyUpdateRequestDTO request) {
        
        CurrencyResponseDTO response = currencyService.updateCurrency(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('MASTER_EDIT') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<Void> deleteCurrency(@PathVariable Long id) {
        currencyService.deleteCurrency(id);
        return ResponseEntity.ok().build();
    }
}
