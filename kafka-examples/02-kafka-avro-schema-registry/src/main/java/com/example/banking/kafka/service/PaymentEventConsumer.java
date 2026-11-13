package com.example.banking.kafka.service;

import com.example.banking.events.PaymentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);

    @KafkaListener(
            topics = "payment-events-avro",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(PaymentEvent event) {
        log.info("Consumed Avro payment event: eventId={}, paymentId={}, accountId={}, amountMinor={}, currency={}, status={}, channel={}, riskScore={}",
                event.getEventId(),
                event.getPaymentId(),
                event.getAccountId(),
                event.getAmountMinor(),
                event.getCurrency(),
                event.getStatus(),
                event.getChannel(),
                event.getRiskScore());
    }
}
