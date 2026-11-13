# Interview questions — synchronous vs asynchronous

## 1. When do you choose REST versus Kafka?

REST is suitable when a caller needs an immediate response. Kafka is suitable when producers publish events for independent downstream processing, multiple consumers, buffering or replay. Most enterprise systems use both.

## 2. Does Kafka make a system faster?

Not automatically. It can remove downstream work from a synchronous request path and absorb bursts, but adds broker hops, asynchronous delay and operational complexity. Measure end-to-end business latency.

## 3. What does a Kafka producer acknowledgement mean?

It means the broker acknowledged the record according to the configured acknowledgement and replication policy. It does not mean all consumers processed the event.

## 4. How do you handle duplicate events?

Use a stable event ID and idempotent consumer processing, often with a durable deduplication record or unique business constraint.

## 5. How do you preserve event ordering?

Kafka preserves order within a partition. Choose a key such as paymentId so events for one payment map to the same partition. There is no total order across all partitions.

## 6. What is eventual consistency?

Different service views of a business fact may become consistent after asynchronous event processing rather than at the same instant. Design user experience, reconciliation and operational handling around that delay.

## 7. Why use an Outbox pattern?

To atomically persist business state and an event record in one local database transaction, then publish the event separately. This reduces the dual-write risk.

## 8. Should every REST call be replaced by messaging?

No. Queries and workflows needing immediate decisions often need synchronous request-response. Choose the interaction based on business semantics, not fashion.
