package com.example.banking.kafka.api;

import com.example.banking.kafka.model.PaymentEvent;
import com.example.banking.kafka.service.PaymentEventProducer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/events")
public class PaymentEventController {

    private final PaymentEventProducer producer;

    public PaymentEventController(PaymentEventProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/payment")
    public CompletableFuture<ResponseEntity<PublishResponse>> publish(
            @RequestBody PaymentEventRequest request) {

        PaymentEvent event = new PaymentEvent(
                UUID.randomUUID().toString(),
                request.paymentId(),
                request.accountId(),
                request.amountMinor(),
                request.currency(),
                "INITIATED",
                Instant.now()
        );

        return producer.publish(event)
                .thenApply(result -> ResponseEntity.accepted()
                        .body(new PublishResponse(
                                event.eventId(),
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset(),
                                "PUBLISHED"
                        )))
                .exceptionally(exception -> ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .body(new PublishResponse(
                                event.eventId(), null, null, null, "PUBLISH_FAILED"
                        )));
    }

    public record PublishResponse(
            String eventId,
            String topic,
            Integer partition,
            Long offset,
            String status
    ) {
    }
}
