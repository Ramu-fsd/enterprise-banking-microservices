package com.ram.fintech.payment.resilience;
public class CircuitBreakerOpenException extends RuntimeException {
    public CircuitBreakerOpenException(String message) { super(message); }
}
