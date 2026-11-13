package com.ram.fintech.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventListener {
    private static final Logger log = LoggerFactory.getLogger(PaymentEventListener.class);

    @KafkaListener(topics = "payment-events", groupId = "notification-service")
    public void onPaymentEvent(PaymentEvent event) {
        log.info("Notification workflow received payment eventId={}, paymentId={}, customerId={}, status={}",
                event.eventId(), event.paymentId(), event.customerId(), event.status());
    }
}
