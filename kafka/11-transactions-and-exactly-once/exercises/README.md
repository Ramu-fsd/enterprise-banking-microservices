# Exercises — Kafka transactions and exactly-once

## Exercise 1: Failure windows
A consumer reads a payment event, publishes a risk result, and commits its offset.
1. What happens if it crashes after publishing but before committing?
2. What happens if it commits the offset before publishing and then crashes?
3. Explain why the two operations need atomic coordination.

## Exercise 2: Transaction lifecycle
Write pseudocode that:
1. Polls a batch.
2. Begins a producer transaction.
3. Publishes one output per input.
4. Adds the next offsets for all processed partitions to the transaction.
5. Commits or aborts safely.

Explain why auto-commit must be disabled.

## Exercise 3: Isolation levels
A topic contains committed records, aborted transactional records and non-transactional records.
Describe what `read_uncommitted` and `read_committed` consumers can observe. Explain the last stable offset.

## Exercise 4: External side-effect boundary
A payment consumer calls a card gateway, receives success, and crashes before committing its Kafka offset.
Design a safe retry strategy using:
- A stable idempotency key.
- Persisted operation state.
- Timeout/unknown-outcome handling.
- Reconciliation.

Explain why Kafka transactions alone cannot prevent a duplicate external charge.

## Exercise 5: Architecture decision
Choose between Kafka transactions, outbox/inbox, and downstream idempotency for each:
1. Kafka input → Kafka output only.
2. SQL update + Kafka event publication.
3. Kafka command → external payment gateway.
4. Kafka event → Redis projection.

State the guarantee and failure boundary for each design.

## Exercise 6: Failure testing
Create a test plan for crashes:
- Before output send.
- After output send but before offsets are added.
- After offsets are added but before commit.
- During commit.
- During consumer group rebalance.
- After producer fencing.

Do not use real payment credentials or live financial transactions.
