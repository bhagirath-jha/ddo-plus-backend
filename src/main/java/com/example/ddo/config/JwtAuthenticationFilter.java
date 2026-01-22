package com.example.ddo.config;

import com.example.ddo.auth.application.service.JwtService;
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
import java.util.Collections;
import java.util.List;

/**
 * JWT Authentication Filter to validate tokens on protected endpoints
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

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
                
                if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Create authentication token
                    List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                            new SimpleGrantedAuthority("ROLE_USER")
                    );
                    
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            email,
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
