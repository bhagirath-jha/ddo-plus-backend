package com.example.ddo.projectmodule.presentation.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectModuleUpdateRequestDTO {

    private String projectModule;

    private String description;

    private Long projectId;

    private Long sort;
}
