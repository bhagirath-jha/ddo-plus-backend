package com.example.ddo.customer.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerCreateRequestDTO {

    @NotBlank(message = "Customer name is required")
    private String name;

    private String description;

    private String pocFromSales;
}
