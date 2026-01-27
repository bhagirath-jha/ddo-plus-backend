package com.example.ddo.project.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectCreateRequestDTO {

    @NotBlank(message = "Project name is required")
    private String name;

    private String purchaseOrder;

    private String sowEndDate;

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Business Unit ID is required")
    private Long businessUnitId;

    @NotBlank(message = "Location city is required")
    private String locationCity;

    @NotBlank(message = "Location country is required")
    private String locationCountry;

    @NotBlank(message = "POC name is required")
    private String pocName;

    @NotBlank(message = "POC email is required")
    @Email(message = "POC email must be a valid email address")
    private String pocEmail;

    @NotBlank(message = "Project type is required")
    private String projectType;

    @NotNull(message = "Payment Term ID is required")
    private Long paymentTermId;

    @NotNull(message = "Currency ID is required")
    private Long currencyId;

    private String projectStatus;
}
