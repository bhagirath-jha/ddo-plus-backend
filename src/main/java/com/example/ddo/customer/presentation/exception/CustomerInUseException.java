package com.example.ddo.customer.presentation.exception;

public class CustomerInUseException extends RuntimeException {
    public CustomerInUseException(String message) {
        super(message);
    }
}
