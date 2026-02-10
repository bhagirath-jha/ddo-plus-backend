package com.example.ddoplus.common.exception;

import com.example.ddoplus.common.dto.ErrorResponse;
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

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex, WebRequest request) {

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

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
            AccessDeniedException ex, WebRequest request) {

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

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            Exception ex, WebRequest request) {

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
