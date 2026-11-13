package com.ram.fintech.redisstreams;

import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/payment-events")
public class PaymentStreamController {
    private final PaymentStreamService service;

    public PaymentStreamController(PaymentStreamService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public PublishResponse publish(@Valid @RequestBody PublishRequest request) {
        String id = service.publish(new PaymentEvent(request.paymentId(), request.customerId(),
                request.amount(), request.currency(), request.status()));
        if (id == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Could not append event");
        return new PublishResponse(id, "Event appended to Redis Stream");
    }

    @PostMapping("/consume")
    public ConsumeResponse consume(@RequestParam(defaultValue = "10") int count) {
        if (count < 1 || count > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "count must be 1..100");
        return new ConsumeResponse(service.consumeNew(count));
    }

    @GetMapping("/stats")
    public StreamStats stats() {
        service.createGroupIfMissing();
        return new StreamStats(service.streamLength(), service.pendingCount());
    }

    public record PublishRequest(@NotBlank String paymentId, @NotBlank String customerId,
            @NotNull @DecimalMin("0.01") BigDecimal amount, @NotBlank String currency, @NotBlank String status) {}
    public record PublishResponse(String streamEntryId, String message) {}
    public record ConsumeResponse(int processed) {}
    public record StreamStats(Long streamLength, Long pendingMessages) {}
}
