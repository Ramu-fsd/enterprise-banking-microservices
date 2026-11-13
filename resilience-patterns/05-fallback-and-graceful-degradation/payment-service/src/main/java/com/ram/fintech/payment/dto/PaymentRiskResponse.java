package com.ram.fintech.payment.dto;

public record PaymentRiskResponse(
        String paymentId,
        String customerId,
        String status,
        String riskLevel,
        String decision,
        String message) {

    public static PaymentRiskResponse completed(String paymentId, String customerId, RiskAssessment risk) {
        return new PaymentRiskResponse(paymentId, customerId, "RISK_CHECK_COMPLETED",
                risk.riskLevel(), risk.decision(), "Risk assessment completed.");
    }

    public static PaymentRiskResponse pending(String paymentId, String customerId) {
        return new PaymentRiskResponse(paymentId, customerId, "RISK_CHECK_PENDING",
                null, "PENDING",
                "Risk assessment is temporarily unavailable. Payment must remain pending.");
    }
}
