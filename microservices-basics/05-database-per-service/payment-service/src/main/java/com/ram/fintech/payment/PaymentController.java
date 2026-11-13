package com.ram.fintech.payment;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final AccountClient accountClient;
    private final PaymentRepository paymentRepository;

    public PaymentController(AccountClient accountClient, PaymentRepository paymentRepository) {
        this.accountClient = accountClient;
        this.paymentRepository = paymentRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentView create(@RequestBody CreatePaymentRequest request) {
        if (request.amount() == null || request.amount().signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        AccountClient.AccountView account = accountClient.getAccount(request.accountId());
        if (!"ACTIVE".equals(account.status())) {
            throw new IllegalStateException("Account is not active");
        }

        Payment payment = paymentRepository.save(new Payment(
                "PAY-" + System.nanoTime(), account.accountNumber(),
                request.amount(), account.currency(), "ACCEPTED"));

        return PaymentView.from(payment);
    }

    public record CreatePaymentRequest(String accountId, BigDecimal amount) {}
    public record PaymentView(String paymentReference, String accountNumber,
                              BigDecimal amount, String currency, String status) {
        static PaymentView from(Payment payment) {
            return new PaymentView(payment.getPaymentReference(), payment.getAccountNumber(),
                    payment.getAmount(), payment.getCurrency(), payment.getStatus());
        }
    }
}
