package com.example.ddo.resourceallocationrequest.presentation.dto;

import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResourceAllocationRequestResponseDTO {

    private Long id;
    private Long fkWttProjectId;
    private Long fkWttEmployeeId;
    private OffsetDateTime startDate;
    private OffsetDateTime endDate;
    private Long allocPercent;
    private String requestStatus;
    private String requestStatusComment;
    private Long requestedTo;
    private Long fkWttResourceAllocationRequestId;
    private String resource;
    private Long fkWttProjectRolesId;
    private Long fkRmId;
    private Long fkRequestedBy;
    private String stDate;
    private String sendAllocationEmail;
    private Long fkWttSubProjectId;
    private Long sort;
    private Long createdById;
    private Long updatedById;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
