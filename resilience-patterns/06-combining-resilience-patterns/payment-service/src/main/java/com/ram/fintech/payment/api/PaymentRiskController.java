package com.ram.fintech.payment.api;

import com.ram.fintech.payment.dto.PaymentRiskResponse;
import com.ram.fintech.payment.resilience.CircuitBreaker;
import com.ram.fintech.payment.resilience.RateLimiter;
import com.ram.fintech.payment.resilience.SemaphoreBulkhead;
import com.ram.fintech.payment.service.ResilientPaymentRiskService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PaymentRiskController {
    private final ResilientPaymentRiskService service;
    private final RateLimiter rateLimiter;
    private final CircuitBreaker circuitBreaker;
    private final SemaphoreBulkhead bulkhead;

    public PaymentRiskController(ResilientPaymentRiskService service, RateLimiter rateLimiter,
                                 CircuitBreaker circuitBreaker, SemaphoreBulkhead bulkhead) {
        this.service = service; this.rateLimiter = rateLimiter;
        this.circuitBreaker = circuitBreaker; this.bulkhead = bulkhead;
    }

    @GetMapping("/payments/{paymentId}/risk/{customerId}")
    public ResponseEntity<PaymentRiskResponse> assess(@PathVariable String paymentId,
                                                       @PathVariable String customerId) {
        try {
            PaymentRiskResponse result = service.assess(paymentId, customerId);
            if ("RISK_CHECK_PENDING".equals(result.status()))
                return ResponseEntity.accepted().body(result);
            return ResponseEntity.ok(result);
        } catch (RateLimiter.RateLimitException ex) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header(HttpHeaders.RETRY_AFTER, "1")
                    .body(PaymentRiskResponse.pending(paymentId, customerId, "Request rate limit exceeded."));
        }
    }

    @GetMapping("/resilience/status")
    public Status status() {
        return new Status(circuitBreaker.snapshot(), rateLimiter.snapshot(), bulkhead.availablePermits());
    }

    public record Status(CircuitBreaker.Snapshot circuitBreaker,
                         RateLimiter.Snapshot rateLimiter, int availableBulkheadPermits) {}
}
