package com.ram.fintech.risk.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class RiskServiceUnavailableException extends RuntimeException {
    public RiskServiceUnavailableException(String message) {
        super(message);
    }
}
