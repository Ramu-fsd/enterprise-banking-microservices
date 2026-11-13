# Kafka Idempotent Consumer

Java 21 + Spring Boot + Kafka + PostgreSQL example showing how to prevent duplicate business processing when Kafka redelivers an event.

## Why idempotency matters

Kafka consumers can receive the same logical event more than once. For example, a consumer may commit a database transaction and then fail before its Kafka offset is committed. Kafka can redeliver that record after restart or rebalance.

For payment processing, duplicate delivery must not create a second ledger posting.

This project uses:
- A stable `eventId` carried in the message.
- A PostgreSQL `processed_events` inbox table with `eventId` as its primary key.
- A PostgreSQL ledger table with a unique constraint on `eventId`.
- One database transaction for inbox insertion and ledger posting.

## Architecture

```text
REST producer
    |
    v
Kafka: payment-events-idempotent
    |
    v
PaymentEventConsumer
    |
    v
PaymentPostingService (@Transactional)
    |                         |
    v                         v
processed_events          payment_ledger_entries
(unique eventId)           (unique eventId)
    \_________________________/
          one DB transaction
```

## Technology

- Java 21
- Spring Boot 3.5.3
- Spring Kafka
- PostgreSQL 16
- Apache Kafka 3.9.1 (KRaft)
- Spring Data JPA / Hibernate
- Maven

## Run on Windows PowerShell

### 1. Start PostgreSQL and Kafka

```powershell
docker compose up -d
docker compose ps
```

Wait for PostgreSQL health and Kafka readiness.

### 2. Build and start the application

```powershell
mvn clean test
mvn spring-boot:run
```

Application URL: `http://localhost:8080`.

Hibernate creates the demo tables with `ddl-auto: update`. Use Flyway or Liquibase in production.

### 3. Publish a payment event

```powershell
$body = @{
  eventId = "EVT-PAY-1001"
  paymentId = "PAY-1001"
  sourceAccount = "ACC-100"
  destinationAccount = "ACC-200"
  amount = 250.00
  currency = "USD"
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/payment-events" `
  -ContentType "application/json" -Body $body
```

The consumer should create one processed-event inbox row and one ledger entry.

### 4. Publish the exact same event again

Run the same PowerShell request again without changing `eventId`.

Expected:
- The consumer logs `DUPLICATE EVENT IGNORED`.
- The ledger remains at one entry for `EVT-PAY-1001`.
- The inbox remains at one row for `EVT-PAY-1001`.

### 5. Verify the ledger and inbox

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/ledger" | ConvertTo-Json -Depth 5

Invoke-RestMethod -Uri "http://localhost:8080/api/ledger/processed-events"
```

Connect to PostgreSQL:

```powershell
docker exec -it idempotent-postgres psql -U payments_app -d payments
```

Run:

```sql
SELECT event_id, payment_id, amount, currency FROM payment_ledger_entries;
SELECT event_id, payment_id, processed_at FROM processed_events;
```

Exit with `\q`.

### 6. Stop services

```powershell
docker compose down
```

Remove containers and their ephemeral data:

```powershell
docker compose down -v
```

## Key implementation points

### Stable event identity

`eventId` identifies the logical event, while `paymentId` identifies the business payment. A payment may legitimately have multiple different events over its lifecycle, so deduplicate by event ID rather than assuming payment ID is always unique per event.

### Atomic database work

`PaymentPostingService.post()` inserts the event ID into the inbox and creates the ledger entry in the same PostgreSQL transaction. If ledger posting fails, the inbox insert rolls back too. A later redelivery can safely retry.

### Unique constraints are essential

An `existsById()` check alone is not concurrency-safe. Two consumer instances can both check that an event is absent before either inserts it. The database primary key / unique constraint is the final concurrency guard.

The sample rethrows a concurrent unique-key race so the transaction rolls back. A production implementation should classify the constraint violation and, in a fresh transaction, confirm whether another instance already completed the event before acknowledging the record.

## At-least-once vs. exactly-once

- Kafka delivery to a consumer is commonly designed as at-least-once.
- A database inbox makes the business side effect idempotent when the inbox insert and business update share one database transaction.
- Kafka's exactly-once processing guarantees apply to Kafka read-process-write flows when configured correctly. They do not automatically make external database writes or payment-provider calls exactly once.
- The combination of Kafka redelivery + idempotent database transaction is a common practical design for reliable microservices.

## Production considerations

1. Keep inbox records for at least the maximum replay/redelivery horizon; deleting them too early can re-enable duplicates.
2. Decide whether the inbox key is globally unique or scoped by consumer/service and event type.
3. Store event type, schema version, source topic, partition, offset and processed timestamp for auditability.
4. Use a unique constraint, not only application-level existence checks.
5. Make external side effects idempotent too. For a payment gateway, pass a stable idempotency key to the provider if supported.
6. Define behavior for the same event ID arriving with a different payload; detect and alert rather than silently accepting it.
7. Monitor duplicate rate, processing failures, inbox growth, consumer lag and transaction latency.
8. Use bounded retries and a DLT for poison messages.
9. Consider partition key and ordering requirements independently from deduplication.
10. Use database migrations and least-privilege credentials.

## Architect-level exercises

- Add a `payload_hash` to the inbox and reject the same event ID with a different payload.
- Add a consumer name to the primary key: `(consumer_name, event_id)` for independent projections.
- Simulate consumer crash after DB commit but before offset commit, then observe safe redelivery.
- Run multiple app instances and test duplicate deliveries arriving concurrently.
- Add an inbox retention/archive strategy.
- Combine this consumer with Project 05's Outbox pattern to build a reliable event-driven payment flow.

## Limitations

- One local Kafka broker and one PostgreSQL container; no HA.
- This project demonstrates database-side idempotency, not external payment-provider idempotency.
- The race-condition unique-key exception is rethrown for transaction rollback; production recovery/classification is an exercise.
- API publishes events directly to Kafka for repeatable testing; a production producer should use an outbox if the event originates from a database transaction.
- Credentials in Docker Compose are local-only placeholders.
- Maven and Docker commands are provided for execution on your Windows machine; this generated archive has not been run in your local Windows environment.
