package com.example.paymentplatform.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payment_ledger", uniqueConstraints = @UniqueConstraint(name = "uk_ledger_event_id", columnNames = "event_id"))
public class PaymentLedgerEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "event_id", nullable = false)
    private String eventId;
    @Column(nullable = false)
    private String paymentId;
    @Column(nullable = false)
    private String accountId;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false)
    private String currency;
    @Column(nullable = false)
    private Instant postedAt;

    protected PaymentLedgerEntry() {}
    public PaymentLedgerEntry(String eventId, String paymentId, String accountId, BigDecimal amount, String currency) {
        this.eventId = eventId; this.paymentId = paymentId; this.accountId = accountId;
        this.amount = amount; this.currency = currency; this.postedAt = Instant.now();
    }
    public Long getId() { return id; }
    public String getEventId() { return eventId; }
    public String getPaymentId() { return paymentId; }
    public String getAccountId() { return accountId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public Instant getPostedAt() { return postedAt; }
}
