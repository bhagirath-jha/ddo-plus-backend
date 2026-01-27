package com.example.ddo.customer.presentation.dto;

import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerResponseDTO {

    private Long id;
    private String name;
    private String description;
    private String pocFromSales;
    private Boolean isActive;
    private Long createdById;
    private Long updatedById;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
