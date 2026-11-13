package com.ram.fintech.eventproducer;

import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment-events")
public class PaymentEventController {
    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    public PaymentEventController(KafkaTemplate<String, PaymentEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public PublishAcknowledgement publish(@RequestBody PaymentEvent event) {
        kafkaTemplate.send("payment-events", event.paymentId(), event);
        return new PublishAcknowledgement(event.eventId(), "SUBMITTED");
    }

    public record PublishAcknowledgement(String eventId, String status) {}
}
