package com.ram.fintech.payment.dto;

public record RiskAssessment(String customerId, String riskLevel, String decision, String evaluatedBy) {}
