package com.example.ddo.currency.presentation.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurrencyCreateRequestDTO {

    @NotBlank(message = "Currency name is required")
    private String name;

    private String symbol;

    @NotNull(message = "INR Equivalent is required")
    @DecimalMin(value = "0.0001", message = "INR Equivalent must be greater than 0")
    private BigDecimal inrEquivalent;
}
