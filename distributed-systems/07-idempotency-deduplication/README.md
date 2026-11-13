# 07 — Idempotency and Deduplication

**Java 21 · Spring Boot 3.5 · PostgreSQL · REST · Testcontainers**

A banking-oriented exercise showing how to make payment retries safe and how to ignore duplicate event deliveries.

## Why idempotency?

A client submits a payment, but the response is lost due to a timeout. The client cannot tell whether the server committed the payment. Retrying without protection can create a second payment. An `Idempotency-Key` identifies the same logical request across retries.

## Architecture

```mermaid
flowchart TD
 C[Mobile or API Client] -->|POST + Idempotency-Key| API[Spring Boot Payment API]
 API --> S[Payment Service]
 S --> DB[(PostgreSQL)]
 DB --> P[payments]
 DB --> K[idempotency_keys]
 E[At-least-once event delivery] --> EC[Event consumer endpoint]
 EC --> D[Deduplication service]
 D --> DB2[(PostgreSQL transaction)]
 DB2 --> PE[processed_events]
 DB2 --> AU[payment_event_audit]
```

## Run locally (Windows PowerShell)

```powershell
cd D:\MY-DEVELOPMENT\07-microservices\distributed-systems\07-idempotency-deduplication
docker compose up -d
mvn spring-boot:run
```

App: `http://localhost:8088`

## Create a payment

```powershell
$body = @{
  fromAccount = "ACC-1001"
  toAccount = "ACC-2002"
  amount = 125.50
  currency = "USD"
} | ConvertTo-Json
$headers = @{ "Idempotency-Key" = "mobile-payment-2026-0001" }
Invoke-RestMethod -Method Post -Uri "http://localhost:8088/api/payments" `
  -Headers $headers -ContentType "application/json" -Body $body
```

Repeat the same request with the same key: the same `paymentId` is returned with `idempotentReplay: true`. Reuse the key with a different payload: HTTP **409 Conflict**.

## Event deduplication

```powershell
$event = @{
  eventId = "evt-payment-9001"
  paymentId = "payment-123"
  eventType = "PAYMENT_SETTLED"
} | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "http://localhost:8088/api/events/consume" `
  -ContentType "application/json" -Body $event
```

Repeat the same event. The second response is `DUPLICATE_IGNORED`.

## APIs

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/payments` | Create or replay payment using `Idempotency-Key` |
| POST | `/api/events/consume` | Demonstrate durable event deduplication by `eventId` |

## Correctness principles

1. Same key + same payload: return the stored response; do not create another payment.
2. Same key + different payload: return 409; never silently reinterpret a key.
3. A database unique constraint is essential; an application-only check-then-insert is race-prone.
4. The processed-event marker and its database side effect share one transaction.
5. At-least-once delivery and duplicate messages are normal in distributed systems.

## Tests

```powershell
mvn test
```

Testcontainers starts PostgreSQL and tests replay, key/payload mismatch, and duplicate event delivery. Docker must be available.

## Production considerations

- Scope keys by tenant/client and operation, e.g. `(tenant_id, operation, idempotency_key)`.
- Define a retention window. Do not delete keys while clients may still retry. Clean up in batches using the indexed timestamp.
- Store only the minimum response required for replay; protect sensitive data.
- Canonicalize request JSON if semantically equivalent JSON representations should hash identically. This starter hashes the serialized request record.
- Authenticate callers, authorize account access, validate key format/length, and apply rate limits.
- For long-running external calls, model `IN_PROGRESS`, `COMPLETED`, and failure states explicitly.
- A local DB key cannot make a remote payment rail atomic; propagate a stable correlation/idempotency key to the downstream provider where supported.
- In Kafka consumers, use a stable event ID and commit the dedupe marker plus business effect in one DB transaction. Offset coordination still needs deliberate design.

**This is not end-to-end exactly-once processing.** The event endpoint represents the transaction a Kafka listener would invoke; this starter does not start Kafka or configure a Kafka listener.

## License

MIT — Copyright (c) 2026 Ramu Boya.
