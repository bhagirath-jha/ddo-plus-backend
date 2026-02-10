package com.example.ddoplus.auth.dto;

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
    private String authToken;
    private List<RoleDTO> roles;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
