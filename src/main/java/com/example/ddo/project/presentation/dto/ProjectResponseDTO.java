package com.example.ddo.project.presentation.dto;

import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectResponseDTO {

    private Long id;
    private String name;
    private String purchaseOrder;
    private String sowEndDate;
    private Long customerId;
    private Long businessUnitId;
    private String locationCity;
    private String locationCountry;
    private String pocName;
    private String pocEmail;
    private String projectType;
    private Long paymentTermId;
    private Long currencyId;
    private String projectStatus;
    private Boolean isActive;
    private Long createdById;
    private Long updatedById;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
