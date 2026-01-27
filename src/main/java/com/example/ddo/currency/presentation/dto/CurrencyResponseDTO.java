package com.example.ddo.currency.presentation.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurrencyResponseDTO {

    private Long id;
    private String name;
    private String symbol;
    private BigDecimal inrEquivalent;
    private String isActive;
    private Long createdById;
    private Long updatedById;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
