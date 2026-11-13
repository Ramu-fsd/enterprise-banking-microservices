package com.ram.fintech.payment.service;

import com.ram.fintech.payment.client.RiskClient;
import com.ram.fintech.payment.dto.PaymentRiskResponse;
import com.ram.fintech.payment.resilience.CircuitBreaker;
import com.ram.fintech.payment.resilience.RateLimiter;
import com.ram.fintech.payment.resilience.SemaphoreBulkhead;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import java.time.Duration;

@Service
public class ResilientPaymentRiskService {
    private final RiskClient riskClient;
    private final RateLimiter rateLimiter;
    private final CircuitBreaker circuitBreaker;
    private final SemaphoreBulkhead bulkhead;
    private final int maxAttempts;
    private final long backoffMillis;

    public ResilientPaymentRiskService(RiskClient riskClient, RateLimiter rateLimiter,
            CircuitBreaker circuitBreaker, SemaphoreBulkhead bulkhead,
            @Value("${resilience.retry.max-attempts:2}") int maxAttempts,
            @Value("${resilience.retry.backoff:100ms}") Duration backoff) {
        if (maxAttempts < 1) throw new IllegalArgumentException("max-attempts must be at least 1");
        this.riskClient = riskClient; this.rateLimiter = rateLimiter;
        this.circuitBreaker = circuitBreaker; this.bulkhead = bulkhead;
        this.maxAttempts = maxAttempts; this.backoffMillis = backoff.toMillis();
    }

    public PaymentRiskResponse assess(String paymentId, String customerId) {
        rateLimiter.acquire();
        try {
            var risk = circuitBreaker.execute(() -> callWithRetry(customerId));
            return PaymentRiskResponse.completed(paymentId, customerId, risk.riskLevel(), risk.decision());
        } catch (RuntimeException ex) {
            return PaymentRiskResponse.pending(paymentId, customerId,
                    "Risk check is unavailable (" + safeReason(ex) + "). Payment remains pending.");
        }
    }

    private com.ram.fintech.payment.dto.RiskAssessment callWithRetry(String customerId) {
        for (int attempt = 1; ; attempt++) {
            try {
                return bulkhead.execute(() -> riskClient.assess(customerId));
            } catch (ResourceAccessException | HttpServerErrorException ex) {
                if (attempt >= maxAttempts) throw ex;
                pause();
            }
        }
    }

    private void pause() {
        if (backoffMillis <= 0) return;
        try { Thread.sleep(backoffMillis); }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Retry interrupted", ex);
        }
    }

    private String safeReason(RuntimeException ex) {
        if (ex instanceof CircuitBreaker.CircuitOpenException) return "circuit breaker open";
        if (ex instanceof SemaphoreBulkhead.BulkheadFullException) return "bulkhead capacity exhausted";
        if (ex instanceof ResourceAccessException) return "downstream timeout or connection failure";
        if (ex instanceof HttpServerErrorException) return "downstream server error";
        return "dependency failure";
    }
}
