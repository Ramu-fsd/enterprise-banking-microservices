package com.ram.fintech.payment.service;

import com.ram.fintech.payment.client.RiskClient;
import com.ram.fintech.payment.dto.RiskAssessment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

@Service
public class PaymentRiskService {
    private final RiskClient riskClient;
    private final int maxAttempts;
    private final long backoffMillis;

    public PaymentRiskService(RiskClient riskClient,
                              @Value("${resilience.retry.max-attempts:3}") int maxAttempts,
                              @Value("${resilience.retry.backoff:150ms}") java.time.Duration backoff) {
        if (maxAttempts < 1) throw new IllegalArgumentException("max-attempts must be at least 1");
        this.riskClient = riskClient;
        this.maxAttempts = maxAttempts;
        this.backoffMillis = backoff.toMillis();
    }

    public RiskAssessment assessRisk(String customerId) {
        for (int attempt = 1; ; attempt++) {
            try {
                return riskClient.assess(customerId);
            } catch (ResourceAccessException | HttpServerErrorException ex) {
                if (attempt >= maxAttempts) {
                    throw new RiskAssessmentFailedException(
                            "Risk assessment failed after " + attempt + " attempt(s)", ex);
                }
                pauseBeforeRetry();
            }
        }
    }

    private void pauseBeforeRetry() {
        if (backoffMillis <= 0) return;
        try {
            Thread.sleep(backoffMillis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RiskAssessmentFailedException("Retry interrupted", ex);
        }
    }
}
