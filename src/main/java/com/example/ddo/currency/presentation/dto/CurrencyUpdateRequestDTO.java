package com.example.ddo.currency.presentation.dto;

import jakarta.validation.constraints.DecimalMin;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurrencyUpdateRequestDTO {

    private String name;

    private String symbol;

    @DecimalMin(value = "0.0001", message = "INR Equivalent must be greater than 0")
    private BigDecimal inrEquivalent;

    private String isActive;
}
