package com.example.ddo.projectresource.presentation.dto;

import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectResourceUpdateRequestDTO {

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
}
