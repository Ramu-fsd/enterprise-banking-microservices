package com.ram.fintech.payment.api;

import com.ram.fintech.payment.client.RiskClient;
import com.ram.fintech.payment.dto.RiskAssessment;
import com.ram.fintech.payment.ratelimit.RateLimitExceededException;
import com.ram.fintech.payment.ratelimit.TokenBucketRateLimiter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PaymentRiskController {
    private final TokenBucketRateLimiter rateLimiter;
    private final RiskClient riskClient;

    public PaymentRiskController(TokenBucketRateLimiter rateLimiter, RiskClient riskClient) {
        this.rateLimiter = rateLimiter;
        this.riskClient = riskClient;
    }

    @GetMapping("/payments/{paymentId}/risk/{customerId}")
    public RiskAssessment assess(@PathVariable String paymentId, @PathVariable String customerId) {
        rateLimiter.acquire();
        return riskClient.assess(customerId);
    }

    @GetMapping("/resilience/rate-limiter")
    public TokenBucketRateLimiter.Snapshot status() {
        return rateLimiter.snapshot();
    }

    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<ErrorResponse> rateLimited(RateLimitExceededException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, Long.toString(ex.retryAfterSeconds()))
                .body(new ErrorResponse("RATE_LIMIT_EXCEEDED", ex.getMessage()));
    }

    @ExceptionHandler(org.springframework.web.client.RestClientException.class)
    public ResponseEntity<ErrorResponse> downstreamFailure(org.springframework.web.client.RestClientException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse("RISK_SERVICE_FAILURE", "Risk service call failed"));
    }

    public record ErrorResponse(String code, String message) {}
}
