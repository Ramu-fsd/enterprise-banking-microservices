package com.ram.fintech.outbox;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {
    @KafkaListener(topics = "${app.kafka.payment-topic}", groupId = "payment-audit-demo")
    public void consume(String payload) {
        // Demo only. A real consumer persists eventId deduplication with its business effect.
        System.out.println("Received PaymentCreated event: " + payload);
    }
}
