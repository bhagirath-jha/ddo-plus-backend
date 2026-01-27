package com.example.ddo.businessunit.presentation.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusinessUnitUpdateRequestDTO {

    private String name;

    private String buOwner;

    private Long employeeId;

    private Long buSponsorEmployeeId;

    private Boolean isActive;
}
