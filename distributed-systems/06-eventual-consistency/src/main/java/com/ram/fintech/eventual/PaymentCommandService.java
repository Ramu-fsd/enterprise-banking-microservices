package com.ram.fintech.eventual;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentCommandService {
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;

    public PaymentCommandService(JdbcTemplate jdbc, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.mapper = mapper;
    }

    @Transactional
    public CommandResponse accept(PaymentRequest request) {
        Instant now = Instant.now();
        jdbc.update("""
                INSERT INTO payments(payment_id, from_account, to_account, amount, status, created_at)
                VALUES (?, ?, ?, ?, 'ACCEPTED', ?)
                """, request.paymentId(), request.fromAccount(), request.toAccount(), request.amount(), now);

        PaymentAccepted event = new PaymentAccepted(UUID.randomUUID().toString(),
                request.paymentId(), request.fromAccount(), request.toAccount(),
                request.amount(), now);
        try {
            jdbc.update("""
                    INSERT INTO outbox_events(event_id, aggregate_id, event_type, payload, status, created_at)
                    VALUES (?, ?, 'PaymentAccepted', ?::jsonb, 'PENDING', ?)
                    """, event.eventId(), request.paymentId(), mapper.writeValueAsString(event), now);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Cannot serialize payment event", ex);
        }
        return new CommandResponse(request.paymentId(), "ACCEPTED", event.eventId(), now);
    }

    public record PaymentRequest(String paymentId, String fromAccount, String toAccount, BigDecimal amount) {}
    public record PaymentAccepted(String eventId, String paymentId, String fromAccount,
                                  String toAccount, BigDecimal amount, Instant occurredAt) {}
    public record CommandResponse(String paymentId, String status, String eventId, Instant acceptedAt) {}
}
