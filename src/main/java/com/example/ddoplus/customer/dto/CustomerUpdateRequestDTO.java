package com.example.ddoplus.customer.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerUpdateRequestDTO {

    private String name;
    private String description;
    private String pocFromSales;
    private Boolean isActive;
}
