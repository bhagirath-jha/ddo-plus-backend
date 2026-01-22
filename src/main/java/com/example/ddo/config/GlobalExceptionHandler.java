package com.example.ddo.config;

import com.example.ddo.auth.presentation.dto.ErrorResponse;
import com.example.ddo.auth.presentation.exception.InvalidCredentialsException;
import com.example.ddo.auth.presentation.exception.UserNotFoundException;
import com.example.ddo.project.presentation.exception.ProjectNotFoundException;
import com.example.ddo.project.presentation.exception.DuplicateProjectException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final DateTimeFormatter DATE_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /**
     * Handle UserNotFoundException - User email not found
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFoundException(
            UserNotFoundException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.UNAUTHORIZED.value())
                .error("USER_NOT_FOUND")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Handle InvalidCredentialsException - Wrong password or missing fields
     */
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentialsException(
            InvalidCredentialsException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.UNAUTHORIZED.value())
                .error("INVALID_CREDENTIALS")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Handle validation errors (MethodArgumentNotValidException)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex, WebRequest request) {
        
        var details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .error("VALIDATION_ERROR")
                .message("Validation failed")
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(details)
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle DataIntegrityViolationException - Database constraint violations
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex, WebRequest request) {
        
        String message = "Data integrity violation";
        if (ex.getMessage() != null && ex.getMessage().contains("unique constraint")) {
            message = "Duplicate entry violates unique constraint";
        }

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.CONFLICT.value())
                .error("DATA_INTEGRITY_VIOLATION")
                .message(message)
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Handle ProjectNotFoundException - Project not found
     */
    @ExceptionHandler(ProjectNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleProjectNotFoundException(
            ProjectNotFoundException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .error("PROJECT_NOT_FOUND")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Handle DuplicateProjectException - Duplicate project name or purchase order
     */
    @ExceptionHandler(DuplicateProjectException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateProjectException(
            DuplicateProjectException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.CONFLICT.value())
                .error("DUPLICATE_PROJECT")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Handle EntityNotFoundException - Generic entity not found
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEntityNotFoundException(
            EntityNotFoundException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .error("ENTITY_NOT_FOUND")
                .message(ex.getMessage() != null ? ex.getMessage() : "Entity not found")
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Handle AccessDeniedException - User authenticated but lacks required authority
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
            AccessDeniedException ex, WebRequest request) {
        
        // Get current user authorities for debugging
        String authoritiesInfo = "Unknown";
        try {
            org.springframework.security.core.Authentication auth = 
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getAuthorities() != null) {
                authoritiesInfo = auth.getAuthorities().stream()
                    .map(a -> a.getAuthority())
                    .collect(java.util.stream.Collectors.joining(", "));
                if (authoritiesInfo.isEmpty()) {
                    authoritiesInfo = "No authorities found";
                }
            }
        } catch (Exception e) {
            authoritiesInfo = "Error retrieving authorities: " + e.getMessage();
        }
        
        String message = ex.getMessage() != null ? ex.getMessage() : "Access denied. You do not have the required permissions.";
        message += " Current user authorities: [" + authoritiesInfo + "]";
        
        System.err.println("=== ACCESS DENIED DEBUG ===");
        System.err.println("Path: " + request.getDescription(false).replace("uri=", ""));
        System.err.println("User Authorities: [" + authoritiesInfo + "]");
        System.err.println("Required: Check @PreAuthorize annotation on the endpoint");
        System.err.println("===========================");
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.FORBIDDEN.value())
                .error("ACCESS_DENIED")
                .message(message)
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.singletonList("Your current authorities: [" + authoritiesInfo + "]. Required: PROJECT_VIEW for GET /api/projects"))
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
    }

    /**
     * Handle all other exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            Exception ex, WebRequest request) {
        
        // Log the full exception stack trace for debugging
        System.err.println("=== EXCEPTION DETAILS ===");
        System.err.println("Exception Type: " + ex.getClass().getName());
        System.err.println("Exception Message: " + ex.getMessage());
        ex.printStackTrace();
        if (ex.getCause() != null) {
            System.err.println("Caused by: " + ex.getCause().getClass().getName());
            System.err.println("Cause Message: " + ex.getCause().getMessage());
            ex.getCause().printStackTrace();
        }
        System.err.println("========================");
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("INTERNAL_SERVER_ERROR")
                .message(ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred. Please try again later.")
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
