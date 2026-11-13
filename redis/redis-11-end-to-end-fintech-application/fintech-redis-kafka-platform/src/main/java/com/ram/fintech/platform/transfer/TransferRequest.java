package com.ram.fintech.platform.transfer;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
public record TransferRequest(@NotNull Long sourceAccountId,@NotNull Long destinationAccountId,
 @NotNull @DecimalMin("0.01") BigDecimal amount) {}
