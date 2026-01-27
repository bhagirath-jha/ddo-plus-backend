package com.example.ddo.project.presentation.dto;

import jakarta.validation.constraints.Email;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectUpdateRequestDTO {

    private String name;

    private String purchaseOrder;

    private String sowEndDate;

    private Long customerId;

    private Long businessUnitId;

    private String locationCity;

    private String locationCountry;

    private String pocName;

    @Email(message = "POC email must be a valid email address")
    private String pocEmail;

    private String projectType;

    private Long paymentTermId;

    private Long currencyId;

    private String projectStatus;

    private Boolean isActive;
}
