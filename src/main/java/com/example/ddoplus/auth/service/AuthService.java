package com.example.ddoplus.auth.service;

import com.example.ddoplus.auth.dto.LoginRequest;
import com.example.ddoplus.auth.dto.LoginResponse;
import com.example.ddoplus.auth.dto.RoleDTO;
import com.example.ddoplus.auth.mapper.UserMapper;
import com.example.ddoplus.common.exception.InvalidCredentialsException;
import com.example.ddoplus.common.exception.UserNotFoundException;
import com.example.ddoplus.security.jwt.JwtService;
import com.example.ddoplus.user.entity.RoleUser;
import com.example.ddoplus.user.entity.User;
import com.example.ddoplus.user.repository.RoleUserRepository;
import com.example.ddoplus.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleUserRepository roleUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            throw new InvalidCredentialsException("Email is required");
        }

        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            throw new InvalidCredentialsException("Password is required");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UserNotFoundException("No account found with this email address"));

        System.out.println("=== LOGIN DEBUG ===");
        System.out.println("Email: " + request.getEmail());
        System.out.println("Stored password hash length: " + (user.getPassword() != null ? user.getPassword().length() : "null"));
        System.out.println("Stored password hash (first 32 chars): " + (user.getPassword() != null && user.getPassword().length() > 32 ? user.getPassword().substring(0, 32) : user.getPassword()));

        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), user.getPassword());
        System.out.println("Password matches: " + passwordMatches);
        System.out.println("===================");

        if (!passwordMatches) {
            throw new InvalidCredentialsException("Incorrect password");
        }

        LoginResponse response = userMapper.userToLoginResponse(user);
        response.setMessage("Login successful");

        String authToken = jwtService.generateToken(user.getId(), user.getEmail());
        response.setAuthToken(authToken);

        try {
            List<RoleUser> roleUsers = roleUserRepository.findByUserIdOrderByRoleName(user.getId());
            List<RoleDTO> roles = roleUsers.stream()
                    .map(roleUser -> RoleDTO.builder()
                            .userId(roleUser.getUserId())
                            .roleName(roleUser.getRoleName())
                            .isDefault(roleUser.getIsDefault())
                            .createdAt(roleUser.getCreatedAt())
                            .updatedAt(roleUser.getUpdatedAt())
                            .build())
                    .collect(Collectors.toList());
            response.setRoles(roles);

            System.out.println("User ID: " + user.getId());
            System.out.println("User roles count: " + roles.size());
            roles.forEach(role -> System.out.println("  - Role: " + role.getRoleName() + " (default: " + role.getIsDefault() + ")"));
        } catch (Exception e) {
            System.err.println("=== WARNING: Failed to fetch user roles ===");
            System.err.println("User ID: " + user.getId());
            System.err.println("Error Type: " + e.getClass().getName());
            System.err.println("Error Message: " + e.getMessage());
            if (e.getCause() != null) {
                System.err.println("Caused by: " + e.getCause().getClass().getName());
                System.err.println("Cause Message: " + e.getCause().getMessage());
            }
            e.printStackTrace(System.err);
            System.err.println("===========================================");
            response.setRoles(java.util.Collections.emptyList());
        }

        return response;
    }
}
