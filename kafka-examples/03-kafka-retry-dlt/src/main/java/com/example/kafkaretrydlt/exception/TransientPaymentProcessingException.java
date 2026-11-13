package com.example.kafkaretrydlt.exception;

public class TransientPaymentProcessingException extends RuntimeException {
    public TransientPaymentProcessingException(String message) {
        super(message);
    }
}
