package com.example.ddoplus.common.exception;

public class CustomerInUseException extends BusinessException {
    public CustomerInUseException(String message) {
        super(message);
    }
}
