package com.example.ddo.auth.presentation.controller;

import com.example.ddo.auth.application.usecase.LoginUseCase;
import com.example.ddo.auth.presentation.dto.LoginRequest;
import com.example.ddo.auth.presentation.dto.LoginResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final LoginUseCase loginUseCase;

    /**
     * Login endpoint - Authenticate user with email and password
     * 
     * @param request LoginRequest with email and password
     * @return LoginResponse with user details on success
     * @throws UserNotFoundException if email not found
     * @throws InvalidCredentialsException if password is incorrect or fields missing
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = loginUseCase.execute(request);
        return ResponseEntity.ok(response);
    }
}
