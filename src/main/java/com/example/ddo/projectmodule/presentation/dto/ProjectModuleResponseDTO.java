package com.example.ddo.projectmodule.presentation.dto;

import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectModuleResponseDTO {

    private Long id;
    private String projectModule;
    private String description;
    private Long projectId;
    private Long sort;
    private Long createdById;
    private Long updatedById;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
