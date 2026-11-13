# Data consistency across services

Each service should own its data. A business workflow spanning multiple service databases is not one local ACID transaction.

## Common approaches

- Saga: coordinate a sequence of local transactions with compensating actions or orchestration.
- Transactional outbox: atomically store business state and an event record, then publish asynchronously.
- Idempotent consumer: safely handle duplicate event delivery.
- Reconciliation: detect and repair business states that remain inconsistent.

## Banking example

A transfer may involve debit, credit, ledger and notification capabilities. Define the business state machine, durable transaction references, timeout handling, compensation rules and reconciliation process. Do not assume a network timeout means the debit did not happen.

## Design questions

- Which service owns the authoritative state?
- What does the customer see while processing is pending?
- Which steps are reversible?
- What is the compensation when a downstream step fails?
- How are duplicate commands and events detected?
- How are stuck workflows identified and repaired?
