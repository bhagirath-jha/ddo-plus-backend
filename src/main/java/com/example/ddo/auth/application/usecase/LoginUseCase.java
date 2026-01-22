package com.example.ddo.auth.application.usecase;

import com.example.ddo.auth.application.service.JwtService;
import com.example.ddo.auth.domain.entity.RoleUser;
import com.example.ddo.auth.domain.entity.User;
import com.example.ddo.auth.domain.repository.RoleUserRepository;
import com.example.ddo.auth.domain.repository.UserRepository;
import com.example.ddo.auth.presentation.dto.LoginRequest;
import com.example.ddo.auth.presentation.dto.LoginResponse;
import com.example.ddo.auth.presentation.dto.RoleDTO;
import com.example.ddo.auth.presentation.exception.InvalidCredentialsException;
import com.example.ddo.auth.presentation.exception.UserNotFoundException;
import com.example.ddo.auth.presentation.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoginUseCase {

    private final UserRepository userRepository;
    private final RoleUserRepository roleUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final JwtService jwtService;

    public LoginResponse execute(LoginRequest request) {
        // Validate input
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            throw new InvalidCredentialsException("Email is required");
        }
        
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            throw new InvalidCredentialsException("Password is required");
        }

        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UserNotFoundException("No account found with this email address"));

        // Verify password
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

        // Map and return response
        LoginResponse response = userMapper.userToLoginResponse(user);
        response.setMessage("Login successful");
        
        // Generate JWT token
        String authToken = jwtService.generateToken(user.getId(), user.getEmail());
        response.setAuthToken(authToken);
        
        // Fetch user roles from rolesUsers table and merge with user data
        // Wrap in try-catch to handle any database errors gracefully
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
            // Log the error but don't fail the login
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
            // Set empty roles list so login still succeeds
            response.setRoles(java.util.Collections.emptyList());
        }
        
        return response;
    }
}
