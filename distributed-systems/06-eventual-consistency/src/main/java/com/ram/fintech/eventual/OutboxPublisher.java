package com.ram.fintech.eventual;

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

    @Scheduled(fixedDelayString = "${app.outbox.poll-delay-ms:1500}")
    public void publishPending() {
        List<OutboxRow> rows = tx.execute(status -> jdbc.query("""
                WITH candidates AS (
                    SELECT event_id FROM outbox_events
                    WHERE status = 'PENDING'
                       OR (status = 'IN_PROGRESS' AND claimed_at < CURRENT_TIMESTAMP - INTERVAL '1 minute')
                    ORDER BY created_at LIMIT 25 FOR UPDATE SKIP LOCKED
                )
                UPDATE outbox_events e
                SET status = 'IN_PROGRESS', claimed_at = CURRENT_TIMESTAMP
                FROM candidates c WHERE e.event_id = c.event_id
                RETURNING e.event_id, e.aggregate_id, e.payload::text
                """, this::mapRow));
        if (rows == null) return;

        for (OutboxRow row : rows) {
            try {
                kafka.send(topic, row.aggregateId(), row.payload()).get(10, TimeUnit.SECONDS);
                jdbc.update("""
                        UPDATE outbox_events SET status = 'PUBLISHED',
                        published_at = CURRENT_TIMESTAMP, attempts = attempts + 1, last_error = NULL
                        WHERE event_id = ?
                        """, row.eventId());
            } catch (Exception ex) {
                jdbc.update("""
                        UPDATE outbox_events SET status = 'PENDING', attempts = attempts + 1, last_error = ?
                        WHERE event_id = ?
                        """, shorten(ex.getMessage()), row.eventId());
            }
        }
    }

    private OutboxRow mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new OutboxRow(rs.getString("event_id"), rs.getString("aggregate_id"), rs.getString("payload"));
    }
    private String shorten(String value) {
        if (value == null) return "Unknown publisher error";
        return value.length() > 500 ? value.substring(0, 500) : value;
    }
    record OutboxRow(String eventId, String aggregateId, String payload) {}
}
