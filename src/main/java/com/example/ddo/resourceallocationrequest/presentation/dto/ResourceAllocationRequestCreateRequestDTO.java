package com.example.ddo.resourceallocationrequest.presentation.dto;

import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResourceAllocationRequestCreateRequestDTO {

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
}
