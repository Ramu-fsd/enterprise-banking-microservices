package com.ram.fintech.redispubsub;

import java.time.Instant;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment-status")
public class PaymentStatusController {
    private final PaymentStatusPublisher publisher;
    private final PaymentStatusSubscriber subscriber;

    public PaymentStatusController(PaymentStatusPublisher publisher, PaymentStatusSubscriber subscriber) {
        this.publisher = publisher;
        this.subscriber = subscriber;
    }

    @PostMapping("/publish")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public PublishResponse publish(@Valid @RequestBody PublishRequest request) {
        String eventId = UUID.randomUUID().toString();
        PaymentStatusEvent event = new PaymentStatusEvent(
                eventId, request.paymentId(), request.status(), Instant.now());
        publisher.publish(event);
        return new PublishResponse(eventId, "Message published; delivery is not persisted or guaranteed");
    }

    @GetMapping("/stats")
    public StatsResponse stats() {
        return new StatsResponse(subscriber.receivedCount());
    }

    public record PublishRequest(@NotBlank String paymentId, @NotBlank String status) {}
    public record PublishResponse(String eventId, String message) {}
    public record StatsResponse(long messagesReceivedByThisInstance) {}
}
