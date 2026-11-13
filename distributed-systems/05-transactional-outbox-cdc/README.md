# 05 — Transactional Outbox Pattern and CDC

**Author:** Ramu Boya | **Java:** 21 | **Spring Boot:** 3.5.7  
**Database:** PostgreSQL | **Messaging:** Apache Kafka

## Objective

Learn how a service can update business data and record an event atomically, then publish that event to Kafka without the dual-write gap.

## The dual-write problem

A service often needs to commit a business change to its database and publish an event to a broker. If the database commit succeeds but Kafka publication fails, downstream services miss the event. If Kafka succeeds but the database rolls back, consumers may receive an event for a change that does not exist.

The transactional outbox writes the business row and an outbox row in the **same local database transaction**. A separate publisher reads pending rows and publishes them to Kafka.

## Architecture

```mermaid
flowchart LR
    Client --> API[Payment API]
    API --> TX[Single PostgreSQL transaction]
    TX --> PAY[(payments table)]
    TX --> OUT[(outbox_events table)]
    OUT --> POLL[Outbox Publisher]
    POLL --> KAFKA[(Kafka: payment-events)]
    KAFKA --> CONSUMER[Consumer]
```

## Project implementation

- PostgreSQL `payments` and `outbox_events` tables.
- Payment creation and outbox insertion in one `@Transactional` method.
- Scheduled publisher sends pending rows to Kafka.
- Outbox status endpoint.
- Kafka consumer logs received events.
- Docker Compose for PostgreSQL, Kafka and the application.

This is the **polling publisher** variant. CDC tools such as Debezium can instead stream committed outbox-table changes from the database log. Debezium is explained conceptually but is not deployed here.

## Run

```powershell
docker compose up --build
```

Application: `http://localhost:8086`  
PostgreSQL host port: `5433`  
Kafka host port: `9092`

## Create a payment

```powershell
$body = @{
  paymentId = "PAY-5001"
  fromAccount = "ACCT-1001"
  toAccount = "ACCT-2001"
  amount = 350.00
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri http://localhost:8086/api/payments `
  -ContentType "application/json" -Body $body
```

Inspect payment and outbox status:

```powershell
Invoke-RestMethod http://localhost:8086/api/payments/PAY-5001
Invoke-RestMethod http://localhost:8086/api/outbox/PAY-5001
```

The publisher polls every two seconds. Once Kafka acknowledges the event, the row is marked `PUBLISHED`. The consumer logs the event in application output.

## Transaction boundary

`INSERT payment` and `INSERT outbox event` happen in one PostgreSQL transaction. Kafka send occurs outside that database transaction. The publisher marks the row published only after Kafka acknowledges the send.

A duplicate can still occur if Kafka accepts the event and the process crashes before the database status update commits. Consumers should be idempotent, using stable `eventId` values for deduplication.

## Polling publisher vs CDC

| Approach | How it works | Trade-off |
|---|---|---|
| Polling publisher | Application queries pending outbox rows | Simple to start; polling and row-claiming need care |
| CDC (e.g. Debezium) | Reads committed database changes from transaction log | Avoids frequent polling; adds connector and operational complexity |

## Architect-level discussion

- Why is writing to DB and Kafka independently unsafe?
- Why must the business row and outbox row share one local transaction?
- Why is delivery usually at-least-once rather than exactly-once end-to-end?
- How do consumers deduplicate by `eventId`?
- How do multiple publisher instances claim work safely?
- What metrics detect outbox backlog and publication lag?
- How does Debezium capture committed outbox events?

## Test

```powershell
mvn test
```

## Limitations

This is a learning implementation. It does not include consumer-side durable deduplication, schema registry, Debezium deployment, Kafka ACLs/TLS, retry backoff/dead-letter handling, partitioning strategy or production database migrations. The publisher atomically claims rows as `IN_PROGRESS` with `FOR UPDATE SKIP LOCKED`; claims older than one minute can be reclaimed after a crashed publisher. Duplicate delivery remains possible across the Kafka-send/database-update boundary.
