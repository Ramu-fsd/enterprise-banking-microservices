package com.example.paymentplatform.service;

import com.example.paymentplatform.api.CreatePaymentRequest;
import com.example.paymentplatform.domain.Payment;
import com.example.paymentplatform.domain.OutboxEvent;
import com.example.paymentplatform.event.PaymentEvent;
import com.example.paymentplatform.repo.PaymentRepository;
import com.example.paymentplatform.repo.OutboxRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class PaymentCommandService {
    private final PaymentRepository payments;
    private final OutboxRepository outbox;
    private final ObjectMapper mapper;

    public PaymentCommandService(PaymentRepository payments, OutboxRepository outbox, ObjectMapper mapper) {
        this.payments = payments; this.outbox = outbox; this.mapper = mapper;
    }

    @Transactional
    public Payment create(CreatePaymentRequest request) {
        String paymentId = "pay-" + UUID.randomUUID();
        String eventId = UUID.randomUUID().toString();
        Payment payment = payments.save(new Payment(paymentId, request.accountId(),
                request.amount(), request.currency()));
        PaymentEvent event = new PaymentEvent(eventId, "PAYMENT_ACCEPTED", paymentId,
                request.accountId(), request.amount(), request.currency(), payment.getCreatedAt());
        try {
            outbox.save(new OutboxEvent(eventId, paymentId, event.eventType(),
                    "payment-events", mapper.writeValueAsString(event)));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not serialize payment event", ex);
        }
        return payment;
    }
}
