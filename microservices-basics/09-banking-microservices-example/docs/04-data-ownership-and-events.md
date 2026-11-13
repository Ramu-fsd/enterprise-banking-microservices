# Data ownership and event contracts

## Database per service

Each service owns its schema and controls access through its API or events. Other services must not query or update its tables directly.

## Event envelope example

```json
{
  "eventId": "evt-uuid",
  "eventType": "PaymentInitiated",
  "schemaVersion": 1,
  "occurredAt": "2026-11-06T10:15:30Z",
  "correlationId": "corr-uuid",
  "paymentId": "PAY-9001",
  "accountId": "ACC-9001",
  "amount": "1250.50",
  "currency": "INR"
}
```

This is an illustrative contract, not a complete production schema. Define PII classification, event key, schema compatibility and retention before implementation.

## Reliability patterns

- Transactional outbox for database + event dual-write risk.
- Idempotent consumers with durable event ID/business-key deduplication.
- Retry with bounded backoff and jitter for transient failures.
- Dead-letter / parking-lot workflow for messages needing investigation.
- Saga orchestration or choreography for multi-step business workflows.
- Reconciliation for stuck or mismatched business state.
- Schema Registry and compatibility policy for Avro/Protobuf/JSON Schema where appropriate.

## Ledger principle

A ledger posting should be atomic within the Ledger Service's own database transaction. A transfer generally requires balanced debit and credit entries in the same ledger transaction boundary. Cross-service coordination is a workflow, not a distributed database transaction.
