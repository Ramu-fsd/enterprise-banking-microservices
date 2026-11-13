package com.example.kafkaidempotent.service;
import com.example.kafkaidempotent.entity.PaymentLedgerEntry;
import com.example.kafkaidempotent.entity.ProcessedEvent;
import com.example.kafkaidempotent.model.PaymentEvent;
import com.example.kafkaidempotent.repository.PaymentLedgerRepository;
import com.example.kafkaidempotent.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class PaymentPostingService {
 private static final Logger log=LoggerFactory.getLogger(PaymentPostingService.class);
 private final ProcessedEventRepository processed;
 private final PaymentLedgerRepository ledger;
 public PaymentPostingService(ProcessedEventRepository processed,PaymentLedgerRepository ledger){
  this.processed=processed;this.ledger=ledger;
 }
 @Transactional
 public void post(PaymentEvent event){
  if(processed.existsById(event.eventId())){
   log.warn("DUPLICATE EVENT IGNORED eventId={} paymentId={}",event.eventId(),event.paymentId());
   return;
  }
  try {
   processed.saveAndFlush(new ProcessedEvent(event.eventId(),event.paymentId()));
   ledger.save(new PaymentLedgerEntry(event.eventId(),event.paymentId(),event.amount(),event.currency()));
   log.info("PAYMENT LEDGER POSTED eventId={} paymentId={} amount={} {}",
    event.eventId(),event.paymentId(),event.amount(),event.currency());
  } catch(DataIntegrityViolationException duplicateRace){
   // A concurrent consumer instance may win the unique eventId insert.
   // Rethrow so the transaction rolls back; production code should classify/retry
   // and confirm the winning inbox record in a fresh transaction.
   throw duplicateRace;
  }
 }
}
