package com.ram.fintech.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentService {
    private final JdbcTemplate jdbc;
    private final ObjectMapper objectMapper;

    public PaymentService(JdbcTemplate jdbc, ObjectMapper objectMapper) {
        this.jdbc = jdbc;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public PaymentResponse create(CreatePaymentRequest request) {
        jdbc.update("""
                INSERT INTO payments(payment_id, from_account, to_account, amount, status, created_at)
                VALUES (?, ?, ?, ?, 'ACCEPTED', ?)
                """, request.paymentId(), request.fromAccount(), request.toAccount(),
                request.amount(), Instant.now());

        String eventId = UUID.randomUUID().toString();
        PaymentCreatedEvent event = new PaymentCreatedEvent(eventId, request.paymentId(),
                request.fromAccount(), request.toAccount(), request.amount(), Instant.now());
        try {
            String payload = objectMapper.writeValueAsString(event);
            jdbc.update("""
                    INSERT INTO outbox_events(event_id, aggregate_id, event_type, payload,
                                              status, created_at, attempts)
                    VALUES (?, ?, 'PaymentCreated', ?::jsonb, 'PENDING', ?, 0)
                    """, eventId, request.paymentId(), payload, Instant.now());
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not serialize PaymentCreated event", ex);
        }
        return new PaymentResponse(request.paymentId(), "ACCEPTED", eventId);
    }

    public PaymentDetails find(String paymentId) {
        return jdbc.query("""
                SELECT payment_id, from_account, to_account, amount, status, created_at
                FROM payments WHERE payment_id = ?
                """, rs -> {
            if (!rs.next()) return null;
            return new PaymentDetails(rs.getString("payment_id"), rs.getString("from_account"),
                    rs.getString("to_account"), rs.getBigDecimal("amount"),
                    rs.getString("status"), rs.getTimestamp("created_at").toInstant());
        }, paymentId);
    }

    public record CreatePaymentRequest(String paymentId, String fromAccount,
                                       String toAccount, BigDecimal amount) {}
    public record PaymentCreatedEvent(String eventId, String paymentId, String fromAccount,
                                      String toAccount, BigDecimal amount, Instant occurredAt) {}
    public record PaymentResponse(String paymentId, String status, String eventId) {}
    public record PaymentDetails(String paymentId, String fromAccount, String toAccount,
                                 BigDecimal amount, String status, Instant createdAt) {}
}
