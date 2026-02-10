package com.example.ddoplus.project.dto;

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
