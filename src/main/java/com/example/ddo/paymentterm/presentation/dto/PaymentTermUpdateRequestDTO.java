package com.example.ddo.paymentterm.presentation.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTermUpdateRequestDTO {

    private String name;

    private String description;
}
