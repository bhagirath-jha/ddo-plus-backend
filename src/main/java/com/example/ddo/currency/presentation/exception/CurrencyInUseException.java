package com.example.ddo.currency.presentation.exception;

public class CurrencyInUseException extends RuntimeException {
    public CurrencyInUseException(String message) {
        super(message);
    }
}
