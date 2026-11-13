package com.ram.fintech.account;

import jakarta.persistence.*;

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, unique = true, length = 30)
    private String accountNumber;

    @Column(name = "customer_id", nullable = false, length = 30)
    private String customerId;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = false, length = 3)
    private String currency;

    protected Account() {}

    public Account(String accountNumber, String customerId, String status, String currency) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.status = status;
        this.currency = currency;
    }

    public Long getId() { return id; }
    public String getAccountNumber() { return accountNumber; }
    public String getCustomerId() { return customerId; }
    public String getStatus() { return status; }
    public String getCurrency() { return currency; }
}
