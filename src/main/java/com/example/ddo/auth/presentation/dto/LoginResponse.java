package com.example.ddo.auth.presentation.dto;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {
    private Long id;
    private String email;
    private String nickname;
    private String phone;
    private String appLang;
    private String message;
    private String authToken; // JWT authentication token
    private List<RoleDTO> roles; // User roles from rolesUsers table
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
