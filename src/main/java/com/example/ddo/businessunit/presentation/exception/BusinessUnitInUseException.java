package com.example.ddo.businessunit.presentation.exception;

public class BusinessUnitInUseException extends RuntimeException {
    public BusinessUnitInUseException(String message) {
        super(message);
    }
}
