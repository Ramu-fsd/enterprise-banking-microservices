package com.example.paymentplatform.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments", indexes = @Index(name = "idx_payments_created_at", columnList = "created_at"))
public class Payment {
    @Id
    private String paymentId;
    @Column(nullable = false)
    private String accountId;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, length = 3)
    private String currency;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;
    @Column(nullable = false)
    private Instant createdAt;

    protected Payment() {}

    public Payment(String paymentId, String accountId, BigDecimal amount, String currency) {
        this.paymentId = paymentId;
        this.accountId = accountId;
        this.amount = amount;
        this.currency = currency;
        this.status = PaymentStatus.ACCEPTED;
        this.createdAt = Instant.now();
    }

    public String getPaymentId() { return paymentId; }
    public String getAccountId() { return accountId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public PaymentStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setStatus(PaymentStatus status) { this.status = status; }
}
