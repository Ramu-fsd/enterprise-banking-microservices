package com.ram.fintech.payment.api;

import com.ram.fintech.payment.client.RiskClient;
import com.ram.fintech.payment.dto.RiskAssessment;
import com.ram.fintech.payment.resilience.CircuitBreaker;
import com.ram.fintech.payment.resilience.CircuitBreakerOpenException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PaymentRiskController {
    private final RiskClient riskClient;
    private final CircuitBreaker circuitBreaker;

    public PaymentRiskController(RiskClient riskClient, CircuitBreaker circuitBreaker) {
        this.riskClient = riskClient;
        this.circuitBreaker = circuitBreaker;
    }

    @GetMapping("/payments/{paymentId}/risk/{customerId}")
    public RiskAssessment assess(@PathVariable String paymentId, @PathVariable String customerId) {
        return circuitBreaker.execute(() -> riskClient.assess(customerId));
    }

    @GetMapping("/resilience/circuit-breaker")
    public CircuitBreaker.Snapshot state() {
        return circuitBreaker.snapshot();
    }

    @ExceptionHandler(CircuitBreakerOpenException.class)
    public ResponseEntity<ErrorResponse> handleOpen(CircuitBreakerOpenException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse("CIRCUIT_OPEN", ex.getMessage()));
    }

    @ExceptionHandler(org.springframework.web.client.RestClientException.class)
    public ResponseEntity<ErrorResponse> handleDownstream(org.springframework.web.client.RestClientException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse("RISK_SERVICE_FAILURE", "Risk service call failed"));
    }

    public record ErrorResponse(String code, String message) {}
}
