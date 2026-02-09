package com.example.ddo.projectrole.presentation.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectRoleUpdateRequestDTO {

    private String name;
    private String description;
    private String isActive;
}
