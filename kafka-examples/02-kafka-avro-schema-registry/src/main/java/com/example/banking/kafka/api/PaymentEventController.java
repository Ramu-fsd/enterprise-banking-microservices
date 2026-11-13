package com.example.banking.kafka.api;

import com.example.banking.kafka.service.PaymentEventProducer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/avro")
public class PaymentEventController {

    private final PaymentEventProducer producer;

    public PaymentEventController(PaymentEventProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/payments")
    public CompletableFuture<ResponseEntity<PublishResponse>> publish(
            @RequestBody PaymentEventRequest request) {

        if (request.paymentId() == null || request.paymentId().isBlank()
                || request.accountId() == null || request.accountId().isBlank()
                || request.currency() == null || request.currency().isBlank()
                || request.amountMinor() <= 0) {
            return CompletableFuture.completedFuture(
                    ResponseEntity.badRequest().body(new PublishResponse(null, "INVALID_REQUEST"))
            );
        }

        return producer.publish(request)
                .thenApply(result -> ResponseEntity.accepted().body(
                        new PublishResponse(
                                result.getProducerRecord().value().getEventId().toString(),
                                "PUBLISHED topic=" + result.getRecordMetadata().topic()
                                        + " partition=" + result.getRecordMetadata().partition()
                                        + " offset=" + result.getRecordMetadata().offset()
                        )
                ))
                .exceptionally(ex -> ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .body(new PublishResponse(null, "PUBLISH_FAILED")));
    }

    public record PublishResponse(String eventId, String status) {
    }
}
