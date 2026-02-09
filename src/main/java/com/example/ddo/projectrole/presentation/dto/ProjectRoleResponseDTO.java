package com.example.ddo.projectrole.presentation.dto;

import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectRoleResponseDTO {

    private Long id;
    private String name;
    private String description;
    private String isActive;
    private Long sort;
    private Long createdById;
    private Long updatedById;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
