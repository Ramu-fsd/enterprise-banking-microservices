# Asynchronous messaging with Kafka

This document explains the event-driven alternative. The executable Kafka producer and consumer exercises are maintained in the repository's dedicated `kafka` and `kafka-examples` folders, avoiding a second competing Kafka setup here.

## Example event

```json
{
  "eventId": "evt-5001",
  "eventType": "PaymentAccepted",
  "paymentId": "PAY-5001",
  "occurredAt": "2026-11-06T10:00:00Z"
}
```

Use an event name that describes a fact that has already happened. A command such as `ProcessPayment` asks a receiver to do something; an event such as `PaymentAccepted` records something that happened.

## Event flow

```mermaid
flowchart LR
    P[Payment Service] -->|publish PaymentAccepted| K[(Kafka topic: payment-events)]
    K --> N[Notification Consumer]
    K --> A[Audit Consumer]
    K --> R[Reporting Consumer]
```

## Production considerations

- Choose a stable event key, often `paymentId`, when per-payment ordering is required.
- Design consumers to be idempotent because duplicate processing is possible.
- Define retry and dead-letter handling for poison messages.
- Use schema compatibility rules and a schema registry for evolving event payloads.
- Consider the Transactional Outbox pattern to avoid committing a database update while losing its corresponding event.
- Monitor consumer lag, processing failures, throughput and broker health.
- Do not assume Kafka provides one global ordering across all partitions.
