package com.example.banking.kafka.service;

import com.example.banking.events.PaymentEvent;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class PaymentEventProducer {

    private static final String TOPIC = "payment-events-avro";
    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    public PaymentEventProducer(KafkaTemplate<String, PaymentEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<SendResult<String, PaymentEvent>> publish(PaymentEventRequest request) {
        PaymentEvent event = PaymentEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setPaymentId(request.paymentId())
                .setAccountId(request.accountId())
                .setAmountMinor(request.amountMinor())
                .setCurrency(request.currency())
                .setStatus("INITIATED")
                .setEventTime(Instant.now().toString())
                .setChannel(request.channel())
                .setRiskScore(null)
                .build();

        // paymentId is the key: ordering is per payment partition, not global.
        return kafkaTemplate.send(TOPIC, event.getPaymentId().toString(), event);
    }
}
