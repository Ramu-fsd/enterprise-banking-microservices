package com.example.fraud.api;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
public record TransactionRequest(@NotBlank String transactionId,@NotBlank String accountId,
 @NotBlank String merchantId,@NotNull @DecimalMin("0.01") BigDecimal amount,
 @NotBlank String currency) {}
