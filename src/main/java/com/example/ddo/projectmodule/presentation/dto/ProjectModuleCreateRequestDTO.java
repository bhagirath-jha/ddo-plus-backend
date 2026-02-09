package com.example.ddo.projectmodule.presentation.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectModuleCreateRequestDTO {

    private String projectModule;

    private String description;

    @NotNull(message = "Project ID is required")
    private Long projectId;

    private Long sort;
}
