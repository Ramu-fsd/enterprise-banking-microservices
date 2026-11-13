package com.example.kafkaidempotent.api;
import com.example.kafkaidempotent.entity.PaymentLedgerEntry;
import com.example.kafkaidempotent.repository.PaymentLedgerRepository;
import com.example.kafkaidempotent.repository.ProcessedEventRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/ledger")
public class LedgerController {
 private final PaymentLedgerRepository ledger;
 private final ProcessedEventRepository processed;
 public LedgerController(PaymentLedgerRepository ledger,ProcessedEventRepository processed){
  this.ledger=ledger;this.processed=processed;
 }
 @GetMapping
 public List<PaymentLedgerEntry> entries(){return ledger.findAll();}
 @GetMapping("/processed-events")
 public Map<String,Long> processedCount(){return Map.of("processedEventCount",processed.count());}
}
