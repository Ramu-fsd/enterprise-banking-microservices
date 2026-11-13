package com.ram.fintech.platform.transfer;
import java.math.BigDecimal;
import java.util.*;
import com.ram.fintech.platform.account.*;
import com.ram.fintech.platform.outbox.OutboxService;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class TransferService {
 private final AccountRepository accounts;private final TransferRepository transfers;
 private final OutboxService outbox;private final MeterRegistry meters;
 public TransferService(AccountRepository accounts,TransferRepository transfers,OutboxService outbox,MeterRegistry meters){
  this.accounts=accounts;this.transfers=transfers;this.outbox=outbox;this.meters=meters;
 }
 @Transactional
 public TransferResponse transfer(String key,TransferRequest r){
  if(key==null||key.isBlank()||key.length()>128)throw new IllegalArgumentException("Valid Idempotency-Key header required");
  Optional<TransferEntity> prior=transfers.findByIdempotencyKey(key);if(prior.isPresent())return prior.get().toResponse();
  if(r.sourceAccountId().equals(r.destinationAccountId()))throw new IllegalArgumentException("Accounts must differ");
  if(r.amount().compareTo(BigDecimal.ZERO)<=0)throw new IllegalArgumentException("Amount must be positive");
  Long low=Math.min(r.sourceAccountId(),r.destinationAccountId()),high=Math.max(r.sourceAccountId(),r.destinationAccountId());
  AccountEntity a=accounts.findByIdForUpdate(low).orElseThrow(()->new AccountNotFoundException(low));
  AccountEntity b=accounts.findByIdForUpdate(high).orElseThrow(()->new AccountNotFoundException(high));
  AccountEntity source=a.getId().equals(r.sourceAccountId())?a:b;
  AccountEntity dest=a.getId().equals(r.destinationAccountId())?a:b;
  if(source.getBalance().compareTo(r.amount())<0)throw new InsufficientFundsException();
  source.setBalance(source.getBalance().subtract(r.amount()));dest.setBalance(dest.getBalance().add(r.amount()));
  TransferEntity transfer=new TransferEntity(UUID.randomUUID().toString(),key,source.getId(),dest.getId(),r.amount());
  transfers.save(transfer);
  outbox.accountChanged(source.getId(),source.getVersion()+1);
  outbox.accountChanged(dest.getId(),dest.getVersion()+1);
  meters.counter("fintech.transfer.completed").increment();
  return transfer.toResponse();
 }
}
