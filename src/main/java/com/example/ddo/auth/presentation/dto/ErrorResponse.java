package com.example.ddo.auth.presentation.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {
    private int statusCode;
    private String errorType;
    private String message;
    private String timestamp;
    private String path;
}
