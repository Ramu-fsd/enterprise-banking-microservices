package com.ram.fintech.payment.service;

import com.ram.fintech.payment.client.RiskClient;
import com.ram.fintech.payment.dto.PaymentRiskResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

@Service
public class PaymentRiskService {
    private final RiskClient riskClient;
    public PaymentRiskService(RiskClient riskClient) { this.riskClient = riskClient; }

    public PaymentRiskResponse assess(String paymentId, String customerId) {
        try {
            var assessment = riskClient.assess(customerId);
            return PaymentRiskResponse.completed(paymentId, customerId, assessment);
        } catch (RestClientException ex) {
            // Safe fallback: do not approve a payment when a mandatory risk check is unavailable.
            return PaymentRiskResponse.pending(paymentId, customerId);
        }
    }
}
