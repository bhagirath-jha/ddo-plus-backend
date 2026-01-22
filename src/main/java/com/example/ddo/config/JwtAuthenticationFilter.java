package com.example.ddo.config;

import com.example.ddo.auth.application.service.JwtService;
import com.example.ddo.auth.domain.repository.RoleUserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * JWT Authentication Filter to validate tokens on protected endpoints
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final RoleUserRepository roleUserRepository;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        
        final String authHeader = request.getHeader("Authorization");
        
        // Skip JWT validation for public endpoints
        String requestPath = request.getRequestURI();
        if (requestPath.startsWith("/api/v1/auth/")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // Check if Authorization header is present and starts with "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"statusCode\":401,\"errorType\":\"UNAUTHORIZED\",\"message\":\"Missing or invalid Authorization header. Please provide a valid token.\",\"path\":\"" + requestPath + "\"}");
            return;
        }
        
        try {
            // Extract token from "Bearer <token>"
            final String jwt = authHeader.substring(7);
            
            // Validate token
            if (jwtService.validateToken(jwt)) {
                // Extract user information from token
                String email = jwtService.extractEmail(jwt);
                Long userId = jwtService.extractUserId(jwt);
                
                if (email != null && userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Load user roles from database and convert to authorities
                    List<SimpleGrantedAuthority> authorities = roleUserRepository.findByUserId(userId)
                            .stream()
                            .map(roleUser -> new SimpleGrantedAuthority(roleUser.getRoleName()))
                            .collect(Collectors.toList());
                    
                    // Log loaded authorities for debugging
                    System.out.println("=== JWT AUTH DEBUG ===");
                    System.out.println("User ID: " + userId);
                    System.out.println("User Email: " + email);
                    System.out.println("Loaded Authorities: " + authorities.stream()
                            .map(a -> a.getAuthority())
                            .collect(Collectors.joining(", ")));
                    System.out.println("======================");
                    
                    // If no roles found, add default role
                    if (authorities.isEmpty()) {
                        System.out.println("WARNING: No roles found for user " + userId + ", adding ROLE_USER");
                        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                    }
                    
                    // Create custom principal that contains userId
                    Map<String, Object> principal = new HashMap<>();
                    principal.put("userId", userId);
                    principal.put("email", email);
                    
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            principal,
                            null,
                            authorities
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            } else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"statusCode\":401,\"errorType\":\"UNAUTHORIZED\",\"message\":\"Invalid or expired token.\",\"path\":\"" + requestPath + "\"}");
                return;
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"statusCode\":401,\"errorType\":\"UNAUTHORIZED\",\"message\":\"Token validation failed: " + e.getMessage() + "\",\"path\":\"" + requestPath + "\"}");
            return;
        }
        
        filterChain.doFilter(request, response);
    }
}
