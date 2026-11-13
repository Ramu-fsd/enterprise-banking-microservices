package com.example.paymentplatform.service;

import com.example.paymentplatform.domain.*;
import com.example.paymentplatform.event.PaymentEvent;
import com.example.paymentplatform.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentPostingService {
    private final ProcessedEventRepository processed;
    private final PaymentLedgerRepository ledger;
    private final PaymentRepository payments;

    public PaymentPostingService(ProcessedEventRepository processed, PaymentLedgerRepository ledger,
                                 PaymentRepository payments) {
        this.processed = processed; this.ledger = ledger; this.payments = payments;
    }

    @Transactional
    public void post(PaymentEvent event) {
        if (processed.existsById(event.eventId())) return;
        processed.save(new ProcessedEvent(event.eventId()));
        ledger.save(new PaymentLedgerEntry(event.eventId(), event.paymentId(), event.accountId(),
                event.amount(), event.currency()));
        payments.findById(event.paymentId()).ifPresent(payment -> {
            payment.setStatus(PaymentStatus.COMPLETED);
            payments.save(payment);
        });
    }
}
