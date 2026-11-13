package com.example.banking.kafka.service;

import com.example.banking.kafka.model.PaymentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);

    @KafkaListener(
            topics = "payment-events",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(PaymentEvent event) {
        log.info("Consumed payment event: eventId={}, paymentId={}, accountId={}, amountMinor={}, currency={}, status={}",
                event.eventId(),
                event.paymentId(),
                event.accountId(),
                event.amountMinor(),
                event.currency(),
                event.status());

        // Replace this log-only handler with idempotent business processing.
    }
}
