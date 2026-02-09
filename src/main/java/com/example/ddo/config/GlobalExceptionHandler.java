package com.example.ddo.config;

import com.example.ddo.auth.presentation.dto.ErrorResponse;
import com.example.ddo.auth.presentation.exception.InvalidCredentialsException;
import com.example.ddo.auth.presentation.exception.UserNotFoundException;
import com.example.ddo.project.presentation.exception.ProjectNotFoundException;
import com.example.ddo.project.presentation.exception.DuplicateProjectException;
import com.example.ddo.customer.presentation.exception.CustomerNotFoundException;
import com.example.ddo.customer.presentation.exception.DuplicateCustomerException;
import com.example.ddo.customer.presentation.exception.CustomerInUseException;
import com.example.ddo.businessunit.presentation.exception.BusinessUnitNotFoundException;
import com.example.ddo.businessunit.presentation.exception.DuplicateBusinessUnitException;
import com.example.ddo.businessunit.presentation.exception.BusinessUnitInUseException;
import com.example.ddo.currency.presentation.exception.CurrencyNotFoundException;
import com.example.ddo.currency.presentation.exception.DuplicateCurrencyException;
import com.example.ddo.currency.presentation.exception.CurrencyInUseException;
import com.example.ddo.paymentterm.presentation.exception.PaymentTermNotFoundException;
import com.example.ddo.paymentterm.presentation.exception.DuplicatePaymentTermException;
import com.example.ddo.paymentterm.presentation.exception.PaymentTermInUseException;
import com.example.ddo.projectmodule.presentation.exception.SubProjectNotFoundException;
import com.example.ddo.projectrole.presentation.exception.ProjectRoleNotFoundException;
import com.example.ddo.projectrole.presentation.exception.DuplicateProjectRoleException;
import com.example.ddo.resourceallocationrequest.presentation.exception.ResourceAllocationRequestNotFoundException;
import com.example.ddo.projectresource.presentation.exception.ProjectResourceNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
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
        
        // Log the full exception for debugging
        System.err.println("=== DATA INTEGRITY VIOLATION DEBUG ===");
        System.err.println("Exception: " + ex.getClass().getName());
        System.err.println("Message: " + ex.getMessage());
        if (ex.getCause() != null) {
            System.err.println("Cause: " + ex.getCause().getClass().getName());
            System.err.println("Cause Message: " + ex.getCause().getMessage());
            ex.getCause().printStackTrace();
        }
        ex.printStackTrace();
        System.err.println("======================================");
        
        String message = "Data integrity violation";
        if (ex.getMessage() != null && ex.getMessage().contains("unique constraint")) {
            message = "Duplicate entry violates unique constraint";
        } else if (ex.getCause() != null && ex.getCause().getMessage() != null) {
            // Include the root cause message for better debugging
            String causeMessage = ex.getCause().getMessage();
            if (causeMessage.contains("column") || causeMessage.contains("does not exist")) {
                message = "Database column mismatch: " + causeMessage;
            } else {
                message = causeMessage;
            }
        }

        List<String> details = new java.util.ArrayList<>();
        if (ex.getCause() != null && ex.getCause().getMessage() != null) {
            details.add("Root cause: " + ex.getCause().getMessage());
        }
        details.add("Full exception: " + ex.getClass().getName());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.CONFLICT.value())
                .error("DATA_INTEGRITY_VIOLATION")
                .message(message)
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(details)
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
     * Handle CustomerNotFoundException
     */
    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCustomerNotFoundException(
            CustomerNotFoundException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .error("CUSTOMER_NOT_FOUND")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Handle DuplicateCustomerException
     */
    @ExceptionHandler(DuplicateCustomerException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateCustomerException(
            DuplicateCustomerException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.CONFLICT.value())
                .error("DUPLICATE_CUSTOMER")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Handle CustomerInUseException
     */
    @ExceptionHandler(CustomerInUseException.class)
    public ResponseEntity<ErrorResponse> handleCustomerInUseException(
            CustomerInUseException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.CONFLICT.value())
                .error("CUSTOMER_IN_USE")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Handle BusinessUnitNotFoundException
     */
    @ExceptionHandler(BusinessUnitNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleBusinessUnitNotFoundException(
            BusinessUnitNotFoundException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .error("BUSINESS_UNIT_NOT_FOUND")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Handle DuplicateBusinessUnitException
     */
    @ExceptionHandler(DuplicateBusinessUnitException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateBusinessUnitException(
            DuplicateBusinessUnitException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.CONFLICT.value())
                .error("DUPLICATE_BUSINESS_UNIT")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Handle BusinessUnitInUseException
     */
    @ExceptionHandler(BusinessUnitInUseException.class)
    public ResponseEntity<ErrorResponse> handleBusinessUnitInUseException(
            BusinessUnitInUseException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.CONFLICT.value())
                .error("BUSINESS_UNIT_IN_USE")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Handle CurrencyNotFoundException
     */
    @ExceptionHandler(CurrencyNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCurrencyNotFoundException(
            CurrencyNotFoundException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .error("CURRENCY_NOT_FOUND")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Handle DuplicateCurrencyException
     */
    @ExceptionHandler(DuplicateCurrencyException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateCurrencyException(
            DuplicateCurrencyException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.CONFLICT.value())
                .error("DUPLICATE_CURRENCY")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Handle CurrencyInUseException
     */
    @ExceptionHandler(CurrencyInUseException.class)
    public ResponseEntity<ErrorResponse> handleCurrencyInUseException(
            CurrencyInUseException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.CONFLICT.value())
                .error("CURRENCY_IN_USE")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Handle PaymentTermNotFoundException
     */
    @ExceptionHandler(PaymentTermNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePaymentTermNotFoundException(
            PaymentTermNotFoundException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .error("PAYMENT_TERM_NOT_FOUND")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Handle SubProjectNotFoundException (Project Module not found)
     */
    @ExceptionHandler(SubProjectNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleSubProjectNotFoundException(
            SubProjectNotFoundException ex, WebRequest request) {

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .error("PROJECT_MODULE_NOT_FOUND")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Handle ProjectRoleNotFoundException
     */
    @ExceptionHandler(ProjectRoleNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleProjectRoleNotFoundException(
            ProjectRoleNotFoundException ex, WebRequest request) {

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .error("PROJECT_ROLE_NOT_FOUND")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Handle DuplicateProjectRoleException
     */
    @ExceptionHandler(DuplicateProjectRoleException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateProjectRoleException(
            DuplicateProjectRoleException ex, WebRequest request) {

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.CONFLICT.value())
                .error("DUPLICATE_PROJECT_ROLE")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Handle ResourceAllocationRequestNotFoundException
     */
    @ExceptionHandler(ResourceAllocationRequestNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceAllocationRequestNotFoundException(
            ResourceAllocationRequestNotFoundException ex, WebRequest request) {

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .error("RESOURCE_ALLOCATION_REQUEST_NOT_FOUND")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Handle ProjectResourceNotFoundException
     */
    @ExceptionHandler(ProjectResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleProjectResourceNotFoundException(
            ProjectResourceNotFoundException ex, WebRequest request) {

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .error("PROJECT_RESOURCE_NOT_FOUND")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Handle DuplicatePaymentTermException
     */
    @ExceptionHandler(DuplicatePaymentTermException.class)
    public ResponseEntity<ErrorResponse> handleDuplicatePaymentTermException(
            DuplicatePaymentTermException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.CONFLICT.value())
                .error("DUPLICATE_PAYMENT_TERM")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Handle PaymentTermInUseException
     */
    @ExceptionHandler(PaymentTermInUseException.class)
    public ResponseEntity<ErrorResponse> handlePaymentTermInUseException(
            PaymentTermInUseException ex, WebRequest request) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.CONFLICT.value())
                .error("PAYMENT_TERM_IN_USE")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now().format(DATE_FORMATTER))
                .path(request.getDescription(false).replace("uri=", ""))
                .details(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Handle NoHandlerFoundException - No controller mapped for this method and path (e.g. wrong URL or method).
     * Returns 404 with clear message instead of 500 "No static resource ...".
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoHandlerFoundException(
            NoHandlerFoundException ex, WebRequest request) {

        String message = "No endpoint " + ex.getHttpMethod() + " " + ex.getRequestURL() + ".";
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .error("NOT_FOUND")
                .message(message)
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
                .details(Collections.singletonList("Your current authorities: [" + authoritiesInfo + "]. This endpoint requires an authority from its @PreAuthorize (e.g. PROJECT_VIEW, MASTER_VIEW, admin, root). Role names like ProjectManager are mapped to these in JwtAuthenticationFilter."))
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
