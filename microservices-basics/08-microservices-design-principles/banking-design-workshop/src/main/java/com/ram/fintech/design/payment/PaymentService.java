package com.ram.fintech.design.payment;

import com.ram.fintech.design.account.AccountQuery;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PaymentService {
    private final AccountQuery accountQuery;
    private final Map<String, Payment> payments = new ConcurrentHashMap<>();

    public PaymentService(AccountQuery accountQuery) {
        this.accountQuery = accountQuery;
    }

    public Payment submit(String paymentId, String accountId, BigDecimal amount) {
        if (paymentId == null || paymentId.isBlank()) throw new IllegalArgumentException("paymentId is required");
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("amount must be positive");
        var account = accountQuery.findActiveAccount(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Active account not found"));
        var payment = new Payment(paymentId, account.accountId(), amount, "ACCEPTED");
        var existing = payments.putIfAbsent(paymentId, payment);
        if (existing != null) throw new IllegalArgumentException("Duplicate paymentId");
        return payment;
    }
}
