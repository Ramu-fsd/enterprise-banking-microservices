package com.ram.fintech.payment.service;

public class RiskAssessmentFailedException extends RuntimeException {
    public RiskAssessmentFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
