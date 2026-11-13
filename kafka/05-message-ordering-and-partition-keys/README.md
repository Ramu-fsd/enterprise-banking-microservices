# 05 — Message Ordering and Partition Key Strategy

## Learning objectives

- Understand Kafka's ordering guarantee and its boundaries.
- Choose partition keys based on business ordering requirements.
- Recognize hot partitions and skewed key distributions.
- Understand how partition count and partitioner behavior affect key placement.
- Design event flows that preserve required ordering without sacrificing scalability unnecessarily.

## 1. What does ordering mean in Kafka?

Kafka preserves the order in which records are appended to a single partition. It does not provide a total ordering guarantee across all partitions of a topic.

If events A, B, and C are written to the same partition in that order, a consumer reading that partition sees them in that order. If they are written to different partitions, there is no guaranteed cross-partition order.

```mermaid
flowchart TB
  T["Topic: account-events"]
  T --> P0["Partition 0: A1 → A2 → A3"]
  T --> P1["Partition 1: B1 → B2 → B3"]
  T --> P2["Partition 2: C1 → C2 → C3"]
```

## 2. Why partition keys matter

A producer record can include a key. The partitioner uses the key to choose a partition. With a consistent keyed partitioning strategy, records with the same key are routed to the same partition while partition count and partitioning configuration remain unchanged.

The key should represent the entity or aggregate for which ordering is required.

Examples:

| Business requirement | Candidate key | Consideration |
|---|---|---|
| Order events for an account | `accountId` | One busy account can become a hot key |
| Order events for an order | `orderId` | Usually distributes across many orders |
| Order events for a payment | `paymentId` | Often each payment has independent lifecycle |
| Order events for a customer | `customerId` | Customers with very different activity levels can skew load |

Do not automatically choose `transactionId` or a random UUID. First identify the required ordering boundary.

## 3. Banking example: account balance events

Suppose account `ACC-1001` produces:

```text
Deposit 500
Withdrawal 100
Transfer debit 50
```

If all events for that account use `accountId=ACC-1001` as the key, they are routed to the same partition under a stable partitioning setup. This preserves their append order in that partition.

If the key is a unique `eventId`, related events may be spread across partitions, and per-account ordering is not guaranteed.

## 4. Ordering versus parallelism

There is a trade-off:

- Fewer partitions or a shared key can preserve a broader ordering scope but limit parallelism.
- More partitions can increase parallelism across independent keys.
- A single hot key remains assigned to one partition and can limit throughput for that key.
- Ordering requirements should be as narrow as the business allows.

A useful design principle is: preserve order per business aggregate, not globally, unless global order is truly required.

## 5. Hot partitions and key skew

A hot partition receives disproportionately high traffic. Common causes include:

- A highly active account or customer key.
- A small key space.
- Null keys with uneven or unsuitable producer behavior.
- A custom partitioner that maps too many records to one partition.

Potential mitigations:

1. Re-evaluate whether the ordering boundary must be account-wide or can be narrower.
2. Identify hot keys using per-partition throughput and lag metrics.
3. Consider key salting only when the business can tolerate losing strict per-entity ordering or can restore it downstream.
4. Separate exceptionally high-volume entities into dedicated topics or processing paths when operationally justified.
5. Increase partitions for general capacity only after evaluating reassignment and key-mapping implications.

Key salting is not a free fix: adding a suffix such as `accountId + shard` spreads load but splits one account's events across partitions, so it removes Kafka's single-partition ordering guarantee for that account.

## 6. What happens when partition count changes?

With common keyed partitioning strategies, the selected partition depends on the key and the current partition count. Increasing partition count can change the mapping for a key. New records for that key may then be written to a different partition from earlier records.

Consequences:

- Historical and new events for the same key can reside in different partitions.
- Consumers have no cross-partition ordering guarantee.
- An in-flight lifecycle can be split across old and new partitions.

Plan partition expansion carefully for topics with strict per-key ordering requirements. Options include controlled migration to a new topic, application-level version/sequence checks, or a maintenance plan that accounts for producers and consumers.

## 7. Producer and consumer behavior can affect observed order

Even when records use the same key, application-level concurrency and retries can affect the order in which business processing completes.

Consider:

- Producer retries and in-flight request settings.
- Multiple producer instances publishing events for the same aggregate.
- Consumer processing that dispatches records to parallel worker threads.
- Asynchronous downstream calls that complete out of order.
- Retry topics that cause later records to be processed before earlier failed records.

If strict per-key processing order matters, design producer sequencing and consumer execution together.

## 8. Example event envelope

```json
{
  "eventId": "evt-10002",
  "aggregateType": "Account",
  "aggregateId": "ACC-1001",
  "aggregateVersion": 42,
  "eventType": "AccountDebited",
  "amount": 100.00,
  "currency": "INR",
  "occurredAt": "2026-11-07T10:15:30Z"
}
```

Possible design:
- Kafka key: `aggregateId`
- `aggregateVersion`: application-level sequence for detecting gaps or stale events
- `eventId`: stable idempotency identity
- `eventType`: domain event classification

The application-level version does not replace Kafka's partition ordering; it provides an additional validation mechanism.

## 9. Spring Kafka producer example

```java
public void publishAccountEvent(AccountEvent event) {
    ProducerRecord<String, AccountEvent> record =
            new ProducerRecord<>(
                    "account-events",
                    event.accountId(), // partition key
                    event
            );

    kafkaTemplate.send(record);
}
```

For strict ordering, also consider concurrent producers, retries, partition expansion, and consumer concurrency. A key alone is not an end-to-end ordering guarantee across the entire system.

## 10. Common interview questions

1. Does Kafka guarantee ordering across a topic?
2. Why is a partition key important?
3. How would you preserve event order for a bank account?
4. What is a hot partition?
5. Why can key salting break ordering?
6. What can happen when partition count increases?
7. Can multiple producer instances publish events for the same key safely in business order?
8. How can consumer-side parallel processing break observed ordering?
9. How would you detect out-of-order or missing aggregate events?
10. When would you choose `accountId`, `paymentId`, or `eventId` as the key?

## 11. Hands-on exercises

- For a banking ledger, identify the correct ordering boundary and candidate key.
- Compare `accountId` and `paymentId` keys for a payment lifecycle.
- Design a strategy for a single account producing 20% of all events.
- Explain the impact of increasing a topic from 12 to 24 partitions.
- Design an event envelope with `eventId` and `aggregateVersion`.
- Explain how a consumer worker pool can process same-partition records out of order.

## Solution Architect checklist

- State the business ordering requirement explicitly.
- Select the narrowest valid aggregate key.
- Measure key distribution and hot-key risk.
- Document partitioner and partition-count assumptions.
- Plan partition expansion and topic migration.
- Ensure producer concurrency and retry behavior align with ordering needs.
- Ensure consumer processing preserves required order.
- Use event identity and aggregate sequence/version checks where appropriate.
- Monitor per-partition throughput and lag.

## Further reading

- [Kafka documentation — design](https://kafka.apache.org/documentation/#design)
- [Producer configuration reference](https://kafka.apache.org/documentation/#producerconfigs)

## Next section

**06 — Delivery Semantics and Acknowledgements**
