# Outbox and Idempotency: Concurrency Model

## Transaction boundary
Within one PostgreSQL transaction:
1. Lock source and destination accounts in deterministic order.
2. Validate account state and available balance.
3. Apply debit and credit.
4. Insert the transfer with a unique idempotency key.
5. Insert outbox event rows.
6. Commit.

Kafka publication happens after commit. The outbox is the durable promise to publish.

## Multi-worker claiming
Claim a batch with `FOR UPDATE SKIP LOCKED`, assign a lease and claim token, then commit the claim transaction. Publish outside that transaction. Mark published only after broker acknowledgement and only if the claim token still matches.

A crash after Kafka accepts an event but before PostgreSQL records publication can cause a duplicate. This is normal at-least-once behavior. Consumers should use an inbox/deduplication table keyed by event ID.

## Idempotency semantics
Persist client/tenant scope, idempotency key, canonical request hash, transfer ID, response result and timestamps.

- Same key + same request hash: return the original result.
- Same key + different request hash: return `409 Conflict`.
- Concurrent first submissions: one insert wins the unique constraint; the losing transaction rolls back, then reads the winner's result in a fresh transaction.

Do not catch a uniqueness exception and continue in the same failed transaction. Use separate Spring transaction boundaries or `TransactionTemplate`.

Canonical hash input should include source account, destination account, normalized amount and currency. Do not hash arbitrary JSON property ordering.
