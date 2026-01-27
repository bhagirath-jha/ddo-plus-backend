package com.example.ddo.paymentterm.presentation.controller;

import com.example.ddo.paymentterm.application.service.PaymentTermService;
import com.example.ddo.paymentterm.presentation.dto.PaymentTermCreateRequestDTO;
import com.example.ddo.paymentterm.presentation.dto.PaymentTermResponseDTO;
import com.example.ddo.paymentterm.presentation.dto.PaymentTermUpdateRequestDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payment-terms")
@RequiredArgsConstructor
public class PaymentTermController {

    private final PaymentTermService paymentTermService;

    @GetMapping
    @PreAuthorize("hasAuthority('MASTER_VIEW') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<List<PaymentTermResponseDTO>> getPaymentTerms(
            @RequestParam(required = false) Long id) {
        
        List<PaymentTermResponseDTO> paymentTerms = paymentTermService.getPaymentTerms(id);
        return ResponseEntity.ok(paymentTerms);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('MASTER_ADD') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<PaymentTermResponseDTO> createPaymentTerm(
            @Valid @RequestBody PaymentTermCreateRequestDTO request) {
        
        PaymentTermResponseDTO response = paymentTermService.createPaymentTerm(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MASTER_EDIT') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<PaymentTermResponseDTO> updatePaymentTerm(
            @PathVariable Long id,
            @Valid @RequestBody PaymentTermUpdateRequestDTO request) {
        
        PaymentTermResponseDTO response = paymentTermService.updatePaymentTerm(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('MASTER_EDIT') or hasAuthority('admin') or hasAuthority('root')")
    public ResponseEntity<Void> deletePaymentTerm(@PathVariable Long id) {
        paymentTermService.deletePaymentTerm(id);
        return ResponseEntity.ok().build();
    }
}
