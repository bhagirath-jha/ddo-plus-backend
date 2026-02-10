package com.example.ddoplus.master.businessunit.dto;

import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusinessUnitResponseDTO {

    private Long id;
    private String name;
    private String buOwner;
    private Long employeeId;
    private Long buSponsorEmployeeId;
    private Boolean isActive;
    private Long createdById;
    private Long updatedById;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
