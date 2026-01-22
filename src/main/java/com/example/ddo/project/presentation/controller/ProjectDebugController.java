package com.example.ddo.project.presentation.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Debug controller to check authentication and authorities
 * This helps diagnose permission issues
 */
@RestController
@RequestMapping("/api/debug")
@RequiredArgsConstructor
public class ProjectDebugController {

    /**
     * GET /api/debug/auth-info
     * Returns current authentication information including authorities
     * No security required - helps debug permission issues
     */
    @GetMapping("/auth-info")
    public ResponseEntity<Map<String, Object>> getAuthInfo() {
        Map<String, Object> response = new HashMap<>();
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null) {
            response.put("authenticated", false);
            response.put("message", "No authentication found");
            return ResponseEntity.ok(response);
        }
        
        response.put("authenticated", authentication.isAuthenticated());
        response.put("principal", authentication.getPrincipal());
        response.put("authorities", authentication.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .collect(Collectors.toList()));
        response.put("authorityCount", authentication.getAuthorities().size());
        
        // Extract userId if available
        if (authentication.getPrincipal() instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
            response.put("userId", principal.get("userId"));
            response.put("email", principal.get("email"));
        }
        
        response.put("message", "Check 'authorities' array. You need 'PROJECT_VIEW' for GET /api/projects");
        
        return ResponseEntity.ok(response);
    }
}
