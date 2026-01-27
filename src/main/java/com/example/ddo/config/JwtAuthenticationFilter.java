package com.example.ddo.config;

import com.example.ddo.auth.application.service.JwtService;
import com.example.ddo.auth.domain.entity.RoleUser;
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
import java.util.*;
import java.util.stream.Collectors;

/**
 * JWT Authentication Filter to validate tokens on protected endpoints
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final RoleUserRepository roleUserRepository;

    /** Map role names from DB to permission authorities used by @PreAuthorize. */
    private static final Map<String, List<String>> ROLE_TO_PERMISSIONS = Map.ofEntries(
            Map.entry("ProjectManager", List.of("PROJECT_VIEW", "PROJECT_ADD", "PROJECT_EDIT", "MASTER_VIEW", "MASTER_ADD", "MASTER_EDIT")),
            Map.entry("admin", List.of("PROJECT_VIEW", "PROJECT_ADD", "PROJECT_EDIT", "MASTER_VIEW", "MASTER_ADD", "MASTER_EDIT")),
            Map.entry("root", List.of("PROJECT_VIEW", "PROJECT_ADD", "PROJECT_EDIT", "MASTER_VIEW", "MASTER_ADD", "MASTER_EDIT")),
            Map.entry("PROJECT_VIEW", List.of("PROJECT_VIEW")),
            Map.entry("PROJECT_ADD", List.of("PROJECT_ADD")),
            Map.entry("PROJECT_EDIT", List.of("PROJECT_EDIT")),
            Map.entry("MASTER_VIEW", List.of("MASTER_VIEW")),
            Map.entry("MASTER_ADD", List.of("MASTER_ADD")),
            Map.entry("MASTER_EDIT", List.of("MASTER_EDIT"))
    );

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
                    // Load roles from DB and build authorities: role name + mapped permissions
                    List<RoleUser> roleUsers = roleUserRepository.findByUserId(userId);
                    Set<String> authoritySet = new LinkedHashSet<>();
                    for (RoleUser ru : roleUsers) {
                        String roleName = ru.getRoleName();
                        if (roleName != null) {
                            authoritySet.add(roleName);
                            List<String> perms = ROLE_TO_PERMISSIONS.get(roleName);
                            if (perms != null) {
                                authoritySet.addAll(perms);
                            }
                        }
                    }
                    if (authoritySet.isEmpty()) {
                        authoritySet.add("ROLE_USER");
                    }
                    List<SimpleGrantedAuthority> authorities = authoritySet.stream()
                            .map(SimpleGrantedAuthority::new)
                            .collect(Collectors.toList());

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
