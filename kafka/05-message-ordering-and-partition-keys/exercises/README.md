# Exercises — Message Ordering and Partition Key Strategy

For each exercise, document the business ordering requirement, key choice, trade-off, and failure scenario.

1. A ledger requires events for each account to be applied in order. Select a key and justify it.
2. Compare `accountId`, `paymentId`, and `eventId` as keys for a payment platform.
3. One account produces 20% of all events. Explain the hot-partition risk and possible mitigations.
4. Explain why key salting can sacrifice per-account ordering.
5. A topic expands from 12 to 24 partitions. What ordering risks should be evaluated?
6. Two producer instances publish updates for the same account. What additional sequencing controls may be needed?
7. A consumer dispatches records to a worker pool. How can it preserve per-key completion order?
8. Design an event envelope using an event ID and aggregate version to detect duplicates and gaps.
