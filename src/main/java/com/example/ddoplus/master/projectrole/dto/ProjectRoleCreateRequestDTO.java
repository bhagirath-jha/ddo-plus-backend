package com.example.ddoplus.master.projectrole.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectRoleCreateRequestDTO {

    @NotBlank(message = "Project role name is required")
    private String name;

    private String description;
}
