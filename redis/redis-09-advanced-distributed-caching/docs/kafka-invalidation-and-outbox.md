# Kafka Cache Invalidation and the Transactional Outbox

## Event-driven invalidation

When a customer profile changes, a service publishes a `CustomerProfileChangedEvent`. A consumer evicts the corresponding Redis cache key so the next read reloads the updated value.

## Why this sample is not yet production-reliable

The sample updates its demo repository and then sends a Kafka message. In a real database-backed service, the database commit and Kafka publish are two separate operations. A process crash between them can commit the data change without publishing the invalidation event.

## Production pattern: transactional outbox

1. Update the business row and insert an outbox event in the same database transaction.
2. A relay or CDC connector reads committed outbox rows.
3. Publish the event to Kafka using a stable key such as customer ID.
4. Consumer processes the event idempotently.
5. Track retries, dead-letter handling, lag, and replay procedures.

## Ordering and stale-write concerns

- Partition by customer ID when per-customer event ordering is required.
- Include a monotonically increasing version.
- Ensure consumers do not apply older versions after newer ones.
- Consider versioned cache keys or compare-version logic for concurrent refresh and invalidation races.
- Treat invalidation as at-least-once and make the consumer idempotent.
