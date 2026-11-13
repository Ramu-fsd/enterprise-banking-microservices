package com.ram.fintech.outbox;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;

@RestController
@RequestMapping("/api/outbox")
public class OutboxController {
    private final JdbcTemplate jdbc;
    public OutboxController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping("/{paymentId}")
    public OutboxStatus getByPayment(@PathVariable String paymentId) {
        return jdbc.query("""
                SELECT event_id, aggregate_id, event_type, status, attempts, created_at,
                       published_at, last_error
                FROM outbox_events WHERE aggregate_id = ?
                ORDER BY created_at DESC LIMIT 1
                """, rs -> {
            if (!rs.next()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Outbox event not found");
            return new OutboxStatus(rs.getString("event_id"), rs.getString("aggregate_id"),
                    rs.getString("event_type"), rs.getString("status"), rs.getInt("attempts"),
                    rs.getTimestamp("created_at").toInstant(),
                    rs.getTimestamp("published_at") == null ? null : rs.getTimestamp("published_at").toInstant(),
                    rs.getString("last_error"));
        }, paymentId);
    }

    public record OutboxStatus(String eventId, String paymentId, String eventType, String status,
                               int attempts, Instant createdAt, Instant publishedAt, String lastError) {}
}
