package com.example.ddo.businessunit.presentation.exception;

public class BusinessUnitNotFoundException extends RuntimeException {
    public BusinessUnitNotFoundException(String message) {
        super(message);
    }
}
