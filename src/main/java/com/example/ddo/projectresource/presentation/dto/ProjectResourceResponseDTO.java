package com.example.ddo.projectresource.presentation.dto;

import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectResourceResponseDTO {

    private Long id;
    private Long fkWttProjectId;
    private Long fkWttEmployeeId;
    private OffsetDateTime startDate;
    private OffsetDateTime endDate;
    private Long allocPercent;
    private String isActive;
    private String description;
    private Long fkWttProjectResourcesId;
    private String resource;
    private Long fkWttProjectRolesId;
    private Long fkRmId;
    private Long fkRequestedBy;
    private Long fkWttSubProjectId;
    private Long sort;
    private Long createdById;
    private Long updatedById;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
