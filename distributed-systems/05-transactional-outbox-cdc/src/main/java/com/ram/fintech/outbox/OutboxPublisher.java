package com.ram.fintech.outbox;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class OutboxPublisher {
    private final JdbcTemplate jdbc;
    private final KafkaTemplate<String, String> kafka;
    private final TransactionTemplate tx;
    private final String topic;

    public OutboxPublisher(JdbcTemplate jdbc, KafkaTemplate<String, String> kafka,
                           TransactionTemplate tx,
                           @Value("${app.kafka.payment-topic}") String topic) {
        this.jdbc = jdbc;
        this.kafka = kafka;
        this.tx = tx;
        this.topic = topic;
    }

    @Scheduled(fixedDelayString = "${app.outbox.poll-delay-ms:2000}")
    public void publishPending() {
        List<OutboxRow> batch = tx.execute(status -> jdbc.query("""
                WITH candidates AS (
                    SELECT event_id
                    FROM outbox_events
                    WHERE status = 'PENDING'
                       OR (status = 'IN_PROGRESS'
                           AND claimed_at < CURRENT_TIMESTAMP - INTERVAL '1 minute')
                    ORDER BY created_at
                    LIMIT 20
                    FOR UPDATE SKIP LOCKED
                )
                UPDATE outbox_events AS event
                SET status = 'IN_PROGRESS', claimed_at = CURRENT_TIMESTAMP
                FROM candidates
                WHERE event.event_id = candidates.event_id
                RETURNING event.event_id, event.aggregate_id, event.payload::text
                """, this::mapRow));
        if (batch == null) return;

        for (OutboxRow row : batch) {
            try {
                kafka.send(topic, row.aggregateId(), row.payload()).get(10, TimeUnit.SECONDS);
                jdbc.update("""
                        UPDATE outbox_events
                        SET status = 'PUBLISHED', published_at = CURRENT_TIMESTAMP,
                            attempts = attempts + 1, last_error = NULL
                        WHERE event_id = ?
                        """, row.eventId());
            } catch (Exception ex) {
                jdbc.update("""
                        UPDATE outbox_events SET attempts = attempts + 1, last_error = ?
                        WHERE event_id = ?
                        """, abbreviate(ex.getMessage()), row.eventId());
            }
        }
    }

    private OutboxRow mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new OutboxRow(rs.getString("event_id"), rs.getString("aggregate_id"),
                rs.getString("payload"));
    }

    private String abbreviate(String message) {
        if (message == null) return "Unknown publisher error";
        return message.length() <= 500 ? message : message.substring(0, 500);
    }

    public record OutboxRow(String eventId, String aggregateId, String payload) {}
}
