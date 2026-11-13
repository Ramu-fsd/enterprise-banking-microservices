package com.ram.fintech.platform.outbox;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Illustrative PostgreSQL claim operation. Reconcile table/column names with Flyway schema.
 * Publish to Kafka after this short claim transaction commits.
 */
@Repository
public class OutboxClaimRepository {
    private final JdbcTemplate jdbc;

    public OutboxClaimRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record ClaimedEvent(long id, String eventId, String aggregateId,
                               String eventType, String payload, UUID claimToken) {}

    @Transactional
    public List<ClaimedEvent> claimBatch(int batchSize, Instant now, Instant leaseUntil) {
        UUID token = UUID.randomUUID();
        String sql = "WITH candidates AS (" +
            " SELECT id FROM outbox_event" +
            " WHERE published_at IS NULL AND (claimed_until IS NULL OR claimed_until < ?)" +
            " ORDER BY created_at FOR UPDATE SKIP LOCKED LIMIT ?" +
            ") UPDATE outbox_event o" +
            " SET claim_token = ?, claimed_until = ?" +
            " FROM candidates c WHERE o.id = c.id" +
            " RETURNING o.id, o.event_id, o.aggregate_id, o.event_type, o.payload, o.claim_token";
        return jdbc.query(sql, (rs, rowNum) -> new ClaimedEvent(
            rs.getLong("id"), rs.getString("event_id"), rs.getString("aggregate_id"),
            rs.getString("event_type"), rs.getString("payload"),
            rs.getObject("claim_token", UUID.class)),
            java.sql.Timestamp.from(now), batchSize, token, java.sql.Timestamp.from(leaseUntil));
    }

    public int markPublished(long id, UUID claimToken, Instant publishedAt) {
        return jdbc.update("UPDATE outbox_event SET published_at = ?, claim_token = NULL, " +
            "claimed_until = NULL WHERE id = ? AND claim_token = ? AND published_at IS NULL",
            java.sql.Timestamp.from(publishedAt), id, claimToken);
    }

    public int releaseClaim(long id, UUID claimToken) {
        return jdbc.update("UPDATE outbox_event SET claim_token = NULL, claimed_until = NULL " +
            "WHERE id = ? AND claim_token = ? AND published_at IS NULL", id, claimToken);
    }
}
