package com.example.ddoplus.master.businessunit.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusinessUnitCreateRequestDTO {

    @NotBlank(message = "Business Unit name is required")
    private String name;

    private String buOwner;

    private Long employeeId;

    private Long buSponsorEmployeeId;
}
