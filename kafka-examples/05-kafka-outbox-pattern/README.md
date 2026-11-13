# Kafka Transactional Outbox Pattern

A Java 21 + Spring Boot + PostgreSQL + Kafka example of the Transactional Outbox pattern for reliable database-to-event publication.

## Why Outbox?

A service often needs to update its database and publish an event. These two operations do not share one local ACID transaction:

- DB commit succeeds, Kafka publish fails: state changes but downstream systems never hear about it.
- Kafka publish succeeds, DB commit fails: downstream systems see an event for state that was rolled back.

The Outbox pattern writes the business row and an event row into the same database transaction. A separate publisher reads pending outbox rows and sends them to Kafka.

## Architecture

```text
Client
  |
  v
Payment REST API
  |
  v
@Transactional PaymentCommandService
  |                         |
  | save payment            | save outbox event
  v                         v
PostgreSQL: payments   PostgreSQL: outbox_events
             \              /
              \-- one DB transaction --/
                         |
                         v
              Scheduled OutboxPublisher
                         |
                         v
                 Kafka payment topic
                         |
                         v
                 Downstream consumer
```

## Technology

- Java 21
- Spring Boot 3.5.3
- Spring Data JPA / Hibernate
- PostgreSQL 16
- Spring Kafka
- Apache Kafka 3.9.1 (KRaft)
- Maven

## Project structure

```text
05-kafka-outbox-pattern/
├── docker-compose.yml
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/example/kafkaoutbox/
    │   │   ├── api/
    │   │   ├── config/
    │   │   ├── consumer/
    │   │   ├── entity/
    │   │   ├── model/
    │   │   ├── repository/
    │   │   ├── service/
    │   │   └── KafkaOutboxApplication.java
    │   └── resources/application.yml
    └── test/java/com/example/kafkaoutbox/model/
```

## Run on Windows PowerShell

### 1. Start PostgreSQL and Kafka

```powershell
docker compose up -d
docker compose ps
```

Wait until PostgreSQL reports healthy and Kafka is ready.

### 2. Build and start the application

```powershell
mvn clean test
mvn spring-boot:run
```

Application URL: `http://localhost:8080`.

Hibernate creates the demo tables automatically using `ddl-auto: update`. For production, use Flyway or Liquibase migrations instead.

### 3. Create a payment

```powershell
$body = @{
  paymentId = "PAY-OUTBOX-1001"
  sourceAccount = "ACC-100"
  destinationAccount = "ACC-200"
  amount = 250.75
  currency = "USD"
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/payments" `
  -ContentType "application/json" -Body $body
```

Expected API response indicates the payment and outbox event were committed to PostgreSQL. The scheduled publisher polls pending events, publishes to Kafka, and marks the outbox row as `PUBLISHED`.

### 4. Verify PostgreSQL rows

```powershell
docker exec -it outbox-postgres psql -U payments_app -d payments
```

Inside `psql`:

```sql
SELECT payment_id, status, amount, currency FROM payments;
SELECT event_id, aggregate_id, topic, status, created_at, published_at, last_error
FROM outbox_events ORDER BY created_at DESC;
```

Exit with `\q`.

### 5. Read the Kafka event

```powershell
docker exec -it outbox-kafka /opt/kafka/bin/kafka-console-consumer.sh `
  --bootstrap-server localhost:9092 `
  --topic payment-events-outbox `
  --from-beginning
```

### 6. Stop services

```powershell
docker compose down
```

To remove local database and broker data (this compose setup does not define persistent named volumes):

```powershell
docker compose down -v
```

## Important implementation notes

- `PaymentCommandService.createPayment()` is one PostgreSQL `@Transactional` method. It persists both the payment and outbox event.
- The publisher is deliberately outside the business command transaction.
- `OutboxPublisher` uses a scheduled poller to find pending rows and publish them.
- It waits for the Kafka send result before marking the row as published.
- The database transaction around `publishOne()` does not make the Kafka send and DB status update atomic. A crash after Kafka accepts the record but before the DB commit can cause a duplicate publish on restart. This is an expected at-least-once delivery window.
- Therefore, downstream consumers must be idempotent, usually by storing and uniquely constraining `eventId` in an inbox/processed-events table.

## Production gaps and architect-level improvements

This is a learning implementation, not a production-grade dispatcher.

1. **Concurrent publishers:** current polling does not claim/lock rows. Multiple application replicas can publish the same pending row. Use `SELECT ... FOR UPDATE SKIP LOCKED`, a lease/claim state, or a CDC-based design.
2. **Batching:** tune batch size, polling interval and producer throughput. Avoid unbounded in-memory batches.
3. **Retry policy:** add bounded exponential retry, next-attempt timestamp, attempt count and terminal failure status. Avoid tight failure loops.
4. **CDC alternative:** Debezium Outbox Event Router can publish committed outbox rows from the database transaction log, reducing custom polling logic.
5. **Ordering:** use aggregate ID as Kafka key, and design per-aggregate sequencing if strict event order is required.
6. **Schema governance:** use Avro/Protobuf/JSON Schema with Schema Registry and compatibility checks.
7. **Security:** use TLS/SASL/ACLs for Kafka, secret management for DB credentials, and avoid sensitive account data in event payloads.
8. **Operations:** monitor outbox backlog count/age, publish latency, failed attempts, duplicate rate and consumer lag.
9. **Retention:** archive or delete published rows according to audit, compliance and recovery requirements.
10. **Migrations:** replace Hibernate schema auto-update with versioned Flyway/Liquibase migrations.

## Architect-level exercises

- Implement `FOR UPDATE SKIP LOCKED` row claiming and prove two app replicas do not publish the same row concurrently.
- Add `attempt_count`, `next_attempt_at`, `published_at`, and `FAILED` terminal state.
- Add a PostgreSQL inbox table to the consumer with a unique `event_id` constraint.
- Replace polling with Debezium CDC and the Outbox Event Router.
- Add integration tests that simulate DB rollback, Kafka outage, and the crash window after Kafka publish but before outbox status commit.

## Limitations

- Single local Kafka broker and one PostgreSQL container; no HA.
- The dispatcher is a deliberately simplified scheduled poller; it is not safe for concurrent multi-instance production use.
- The consumer logs events and does not implement an inbox/idempotency store.
- Credentials in Docker Compose are local-development placeholders only.
- Maven and Docker commands are provided for execution on your Windows machine; this generated archive has not been run in your local Windows environment.
