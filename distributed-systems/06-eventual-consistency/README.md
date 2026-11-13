# 06 — Eventual Consistency and CQRS Read Models

**Author:** Ramu Boya | **Java:** 21 | **Spring Boot:** 3.5.7  
**Messaging:** Apache Kafka | **Database:** PostgreSQL

## Objective

Understand how independently updated services and read models converge over time, and how CQRS separates command-side business decisions from query-side projections.

## Concepts

- Eventual consistency: replicas/projections may temporarily lag but converge when events are successfully processed.
- CQRS: command and query responsibilities are modeled separately; this does not require separate databases in every design.
- Projection: a consumer transforms domain events into a query-optimized view.
- Replay and rebuild: projections can be reconstructed from retained events, if the event history and schema evolution support it.
- Reconciliation: compare authoritative state with derived/read-model state and repair differences.
- Projection lag: measure the delay between event creation and read-model application.

## Banking scenario

A payment command is accepted and persisted to PostgreSQL. A `PaymentAccepted` event is written to the outbox in the same transaction. The outbox publisher sends the event to Kafka. A projection consumer updates a payment-history read model in PostgreSQL.

The command API and query API use separate tables:
- `payments` — authoritative command-side record.
- `payment_history_view` — query-side projection.

This module is a runnable single Spring Boot application with PostgreSQL and Kafka in Docker Compose. The projection consumer is intentionally simple and demonstrates eventual convergence; it is not a production-grade event-processing platform.

## Architecture

```mermaid
flowchart LR
  Client --> CMD[Payment Command API]
  CMD --> TX[(PostgreSQL transaction)]
  TX --> PAY[(payments)]
  TX --> OUT[(outbox_events)]
  OUT --> PUB[Outbox Publisher]
  PUB --> K[(Kafka payment-events)]
  K --> PROJ[Projection Consumer]
  PROJ --> VIEW[(payment_history_view)]
  Client --> QRY[Payment History Query API]
  QRY --> VIEW
```

## Run

```powershell
docker compose up --build
```

Application: `http://localhost:8087`  
PostgreSQL host port: `5434`  
Kafka host port: `9093`

## Create a payment

```powershell
$body = @{
  paymentId = "PAY-6001"
  fromAccount = "ACCT-1001"
  toAccount = "ACCT-2001"
  amount = 875.00
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri http://localhost:8087/api/payments `
  -ContentType "application/json" -Body $body
```

The command response is returned from the write side. The query-side projection may not exist immediately.

Check query model:

```powershell
Invoke-RestMethod http://localhost:8087/api/payment-history/PAY-6001
```

If the event has not been consumed yet, the query endpoint returns 404. Retry after a short delay and observe the projection appear.

Projection health and lag:

```powershell
Invoke-RestMethod http://localhost:8087/api/projections/status
```

## Rebuild the projection

This learning project includes a rebuild endpoint that clears and replays payment records from the authoritative `payments` table for demonstration. A real event-sourced rebuild would replay a retained event log, often into a new projection version, then switch readers safely.

```powershell
Invoke-RestMethod -Method Post http://localhost:8087/api/projections/rebuild
```

## Architect-level discussion

- Why separate command and query models?
- Why is a query model eventually consistent?
- How should a UI handle a just-submitted payment that is not yet visible in history?
- What is projection lag and how do you measure it?
- How do you replay events safely?
- How do you version event schemas and projections?
- How do you reconcile a projection against the authoritative source?
- When is CQRS unnecessary complexity?

## Limitations

The event payload is a compact demo schema. The projection consumer performs an upsert keyed by payment ID, but this is not a complete event deduplication strategy for arbitrary event streams. The rebuild reads the authoritative payments table rather than replaying an immutable event log. No schema registry, consumer retry/DLT policy, distributed tracing, authorization, or production reconciliation workflow is included.
