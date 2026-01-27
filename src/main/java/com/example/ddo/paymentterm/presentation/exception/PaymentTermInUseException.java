package com.example.ddo.paymentterm.presentation.exception;

public class PaymentTermInUseException extends RuntimeException {
    public PaymentTermInUseException(String message) {
        super(message);
    }
}
