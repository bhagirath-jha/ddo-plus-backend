package com.example.ddo.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Utility class to extract user information from SecurityContext.
 * Assumes JWT authentication will populate the Authentication principal with user ID.
 */
@Component
public class SecurityContextUtil {

    /**
     * Extracts the current user ID from SecurityContext.
     * This method extracts userId from the JWT authentication principal (Map).
     * 
     * @return Current user ID from JWT token
     * @throws IllegalStateException if user is not authenticated
     */
    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("User is not authenticated");
        }

        Object principal = authentication.getPrincipal();
        
        // If principal is a Map (from JwtAuthenticationFilter), extract userId
        if (principal instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> principalMap = (Map<String, Object>) principal;
            Object userIdObj = principalMap.get("userId");
            if (userIdObj instanceof Long) {
                return (Long) userIdObj;
            } else if (userIdObj instanceof Integer) {
                return ((Integer) userIdObj).longValue();
            } else if (userIdObj instanceof Number) {
                return ((Number) userIdObj).longValue();
            }
        }
        
        // If principal is a Long (user ID), return it directly
        if (principal instanceof Long) {
            return (Long) principal;
        }
        
        // If principal is a String representation of user ID, parse it
        if (principal instanceof String) {
            try {
                return Long.parseLong((String) principal);
            } catch (NumberFormatException e) {
                throw new IllegalStateException("Unable to extract user ID from authentication principal");
            }
        }
        
        // If principal is a UserDetails or custom User object, extract ID
        // This can be extended based on actual JWT implementation
        throw new IllegalStateException("Unable to extract user ID from authentication principal. Principal type: " + 
                                       (principal != null ? principal.getClass().getName() : "null"));
    }
}
