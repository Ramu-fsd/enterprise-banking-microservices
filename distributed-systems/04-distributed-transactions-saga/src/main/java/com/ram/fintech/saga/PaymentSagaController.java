package com.ram.fintech.saga;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api")
public class PaymentSagaController {

    private final PaymentSagaService sagaService;

    public PaymentSagaController(PaymentSagaService sagaService) {
        this.sagaService = sagaService;
    }

    @PostMapping("/payments")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public PaymentSagaService.SagaResult start(@Valid @RequestBody PaymentRequest request) {
        return sagaService.execute(new PaymentSagaService.PaymentCommand(
                request.paymentId(), request.fromAccount(), request.toAccount(), request.amount()));
    }

    @GetMapping("/payments/{paymentId}")
    public PaymentSagaService.SagaResult get(@PathVariable String paymentId) {
        try {
            return sagaService.find(paymentId);
        } catch (PaymentSagaService.SagaNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    @PostMapping("/simulation/failure")
    public SimulationResponse configureFailure(@RequestParam String paymentId,
                                                @RequestParam String step) {
        if (!step.matches("PAYMENT_HOLD|ACCOUNT_DEBIT|LEDGER_POST")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported failure step");
        }
        sagaService.configureFailure(paymentId, step);
        return new SimulationResponse(paymentId, step, "CONFIGURED");
    }

    @DeleteMapping("/simulation/failure")
    public SimulationResponse clearFailure(@RequestParam String paymentId) {
        sagaService.clearFailure(paymentId);
        return new SimulationResponse(paymentId, "NONE", "CLEARED");
    }

    @GetMapping("/accounts/{accountId}/balance")
    public BalanceResponse balance(@PathVariable String accountId) {
        try {
            return new BalanceResponse(accountId, sagaService.balance(accountId));
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    public record PaymentRequest(@NotBlank String paymentId, @NotBlank String fromAccount,
                                 @NotBlank String toAccount, @NotNull @DecimalMin("0.01") BigDecimal amount) {}
    public record SimulationResponse(String paymentId, String step, String status) {}
    public record BalanceResponse(String accountId, BigDecimal balance) {}
}
