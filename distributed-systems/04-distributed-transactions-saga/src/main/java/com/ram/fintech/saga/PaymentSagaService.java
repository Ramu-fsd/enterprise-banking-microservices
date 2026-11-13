package com.ram.fintech.saga;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PaymentSagaService {

    private final Map<String, SagaResult> sagas = new ConcurrentHashMap<>();
    private final Map<String, BigDecimal> balances = new ConcurrentHashMap<>();
    private final Map<String, String> failureByPayment = new ConcurrentHashMap<>();

    public PaymentSagaService() {
        balances.put("ACCT-1001", new BigDecimal("10000.00"));
        balances.put("ACCT-2001", new BigDecimal("5000.00"));
    }

    public synchronized SagaResult execute(PaymentCommand command) {
        SagaResult existing = sagas.get(command.paymentId());
        if (existing != null) {
            return existing;
        }

        List<StepEvent> history = new ArrayList<>();
        SagaStatus status = SagaStatus.STARTED;
        boolean holdPlaced = false;
        boolean debited = false;

        try {
            history.add(event("PAYMENT_HOLD", "STARTED", "Place payment hold"));
            failIfConfigured(command.paymentId(), "PAYMENT_HOLD");
            holdPlaced = true;
            history.add(event("PAYMENT_HOLD", "COMPLETED", "Payment hold placed"));

            history.add(event("ACCOUNT_DEBIT", "STARTED", "Debit payer account"));
            failIfConfigured(command.paymentId(), "ACCOUNT_DEBIT");
            debit(command.fromAccount(), command.amount());
            debited = true;
            history.add(event("ACCOUNT_DEBIT", "COMPLETED", "Payer account debited"));

            history.add(event("LEDGER_POST", "STARTED", "Post ledger entry"));
            failIfConfigured(command.paymentId(), "LEDGER_POST");
            history.add(event("LEDGER_POST", "COMPLETED", "Ledger entry posted"));

            status = SagaStatus.COMPLETED;
        } catch (RuntimeException failure) {
            history.add(event("SAGA", "FAILED", failure.getMessage()));
            boolean compensationSucceeded = true;

            if (debited) {
                try {
                    history.add(event("ACCOUNT_DEBIT_COMPENSATION", "STARTED", "Reverse account debit"));
                    credit(command.fromAccount(), command.amount());
                    history.add(event("ACCOUNT_DEBIT_COMPENSATION", "COMPLETED", "Debit reversal recorded"));
                } catch (RuntimeException compensationFailure) {
                    compensationSucceeded = false;
                    history.add(event("ACCOUNT_DEBIT_COMPENSATION", "FAILED", compensationFailure.getMessage()));
                }
            }

            if (holdPlaced) {
                history.add(event("PAYMENT_HOLD_COMPENSATION", "STARTED", "Release payment hold"));
                history.add(event("PAYMENT_HOLD_COMPENSATION", "COMPLETED", "Payment hold released"));
            }

            status = compensationSucceeded ? SagaStatus.COMPENSATED : SagaStatus.COMPENSATION_FAILED;
        }

        SagaResult result = new SagaResult(command.paymentId(), status, command.fromAccount(),
                command.toAccount(), command.amount(), balances.get(command.fromAccount()),
                List.copyOf(history), Instant.now());
        sagas.put(command.paymentId(), result);
        return result;
    }

    public SagaResult find(String paymentId) {
        SagaResult result = sagas.get(paymentId);
        if (result == null) throw new SagaNotFoundException(paymentId);
        return result;
    }

    public void configureFailure(String paymentId, String step) {
        failureByPayment.put(paymentId, step);
    }

    public void clearFailure(String paymentId) {
        failureByPayment.remove(paymentId);
    }

    public BigDecimal balance(String accountId) {
        BigDecimal result = balances.get(accountId);
        if (result == null) throw new IllegalArgumentException("Unknown account: " + accountId);
        return result;
    }

    private void failIfConfigured(String paymentId, String step) {
        if (step.equals(failureByPayment.get(paymentId))) {
            throw new SimulatedStepFailure("Simulated failure at " + step);
        }
    }

    private void debit(String accountId, BigDecimal amount) {
        balances.compute(accountId, (id, current) -> {
            if (current == null) throw new IllegalArgumentException("Unknown account: " + id);
            if (current.compareTo(amount) < 0) throw new IllegalStateException("Insufficient funds");
            return current.subtract(amount);
        });
    }

    private void credit(String accountId, BigDecimal amount) {
        balances.compute(accountId, (id, current) -> {
            if (current == null) throw new IllegalArgumentException("Unknown account: " + id);
            return current.add(amount);
        });
    }

    private StepEvent event(String step, String state, String detail) {
        return new StepEvent(step, state, detail, Instant.now());
    }

    public record PaymentCommand(String paymentId, String fromAccount, String toAccount, BigDecimal amount) {}
    public record StepEvent(String step, String state, String detail, Instant occurredAt) {}
    public record SagaResult(String paymentId, SagaStatus status, String fromAccount, String toAccount,
                             BigDecimal amount, BigDecimal payerBalanceAfter,
                             List<StepEvent> history, Instant completedAt) {}
    public enum SagaStatus { STARTED, COMPLETED, COMPENSATED, COMPENSATION_FAILED }

    public static class SimulatedStepFailure extends RuntimeException {
        public SimulatedStepFailure(String message) { super(message); }
    }
    public static class SagaNotFoundException extends RuntimeException {
        public SagaNotFoundException(String id) { super("Saga not found: " + id); }
    }
}
