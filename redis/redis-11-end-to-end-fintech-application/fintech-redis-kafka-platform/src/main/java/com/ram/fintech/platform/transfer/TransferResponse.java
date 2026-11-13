package com.ram.fintech.platform.transfer;
import java.math.BigDecimal;
import java.time.Instant;
public record TransferResponse(String transferId,Long sourceAccountId,Long destinationAccountId,
 BigDecimal amount,String status,Instant createdAt) {}
