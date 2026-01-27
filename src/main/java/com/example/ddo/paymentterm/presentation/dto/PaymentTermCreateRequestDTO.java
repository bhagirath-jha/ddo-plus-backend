package com.example.ddo.paymentterm.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTermCreateRequestDTO {

    @NotBlank(message = "Payment Term name is required")
    private String name;

    private String description;
}
