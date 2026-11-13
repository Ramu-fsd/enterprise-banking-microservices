# 11. Kafka Transactions and Exactly-Once Semantics

## Why this matters

A payment platform may consume an event, calculate a risk decision, and publish a result. If the process crashes between publishing the result and committing the input offset, the input may be processed again. Kafka transactions allow a Kafka application to atomically publish output records and commit consumed offsets.

The critical boundary: Kafka's exactly-once processing guarantees apply to Kafka transactional workflows. They do **not** automatically make a database update, HTTP call, email, or external payment action exactly once.

## Learning objectives

- Understand the failure window in consume-process-produce applications.
- Explain producer idempotence versus Kafka transactions.
- Configure a transactional producer with a unique `transactional.id`.
- Explain `beginTransaction`, `sendOffsetsToTransaction`, `commitTransaction` and `abortTransaction`.
- Understand `read_committed` and `read_uncommitted`.
- Distinguish Kafka-to-Kafka exactly-once from external side-effect idempotency.
- Design safe payment processing with an outbox/inbox or idempotency key.

## 1. The duplicate-output failure window

Consider a service that consumes `payment-authorized`, calculates a fraud result, and publishes `payment-risk-evaluated`.

Without a transaction, two independent actions occur:
1. Publish output record.
2. Commit the consumed input offset.

If the process crashes after step 1 but before step 2, Kafka can deliver the input again after restart. The service may publish a duplicate output.

Reversing the order is not safe either: if the offset is committed before output publication and the process crashes, the output can be lost.

See [consume-process-produce.mmd](diagrams/consume-process-produce.mmd).

## 2. Producer idempotence vs transactions

| Capability | Producer idempotence | Kafka transactions |
|---|---|---|
| Main purpose | Prevent duplicate log entries caused by producer retries | Atomically commit multiple Kafka writes and consumed offsets |
| Scope | A producer session/producer identity and partition sequencing | A transaction spanning Kafka partitions/topics and offsets |
| Atomic input offset + output | No | Yes, when offsets are sent to the transaction |
| External database/API | No | No |
| Typical configuration | `enable.idempotence=true` | Idempotence plus `transactional.id` and transaction APIs |

Idempotence is important for reliable producer retries, but it is not a replacement for a transaction when an application must atomically publish output and advance consumed offsets.

## 3. Transaction lifecycle

A transactional producer typically follows this lifecycle:

1. Configure a unique, stable `transactional.id` for each logical producer instance.
2. Initialize transactions with `initTransactions()`.
3. Begin a transaction with `beginTransaction()`.
4. Publish one or more output records.
5. Add the consumed offsets to the same transaction using `sendOffsetsToTransaction(...)`.
6. Commit with `commitTransaction()`.

If processing fails before commit, call `abortTransaction()` and allow the input to be retried. A committed transaction makes its Kafka output and included offsets visible atomically to `read_committed` consumers.

A `transactional.id` enables recovery across producer sessions and fencing of older producer instances using the same ID. Ensure concurrently active instances do not accidentally share the same ID. A replacement instance for the same logical task may reuse the ID to fence the old instance.

## 4. Transactional consume-process-produce flow

See [transactional-consume-process-produce.mmd](diagrams/transactional-consume-process-produce.mmd).

Conceptual Java flow (illustrative API-level pseudocode; adapt to the Kafka client version and consumer assignment model):

```java
producer.initTransactions();

while (running) {
    ConsumerRecords<String, PaymentEvent> records =
        consumer.poll(Duration.ofMillis(500));

    if (records.isEmpty()) {
        continue;
    }

    producer.beginTransaction();
    try {
        for (ConsumerRecord<String, PaymentEvent> record : records) {
            RiskResult result = evaluate(record.value());

            producer.send(new ProducerRecord<>(
                "payment-risk-evaluated",
                record.key(),
                result
            ));
        }

        Map<TopicPartition, OffsetAndMetadata> offsets =
            offsetsAfter(records); // next offset for each processed partition

        producer.sendOffsetsToTransaction(
            offsets,
            consumer.groupMetadata()
        );

        producer.commitTransaction();
    } catch (Exception ex) {
        producer.abortTransaction();
        throw ex; // production code must classify retriable/fatal failures
    }
}
```

Important implementation details:
- Commit the **next offset** after the last processed record for each partition.
- Use the consumer group metadata overload supported by your Kafka client version.
- Do not independently call `consumer.commitSync()` for offsets that are meant to be part of the transaction.
- Disable auto-commit for this processing pattern.
- Ensure processing is complete before adding offsets to the transaction.
- Handle `ProducerFencedException`, transaction timeout and fatal producer errors correctly; some errors require closing/recreating the producer rather than blindly retrying.
- Keep transactions bounded. Long-running transactions can hold back the last stable offset and delay `read_committed` consumers.

## 5. Consumer isolation levels

| Setting | Behavior |
|---|---|
| `read_uncommitted` | Can read records from aborted and committed transactions, as well as non-transactional records |
| `read_committed` | Returns only committed transactional records and non-transactional records; aborted transactional records are hidden |

For downstream services that must not act on aborted transactional output, configure `isolation.level=read_committed`.

`read_committed` consumers read only up to the last stable offset (LSO), so an open transaction can temporarily delay visibility of later records in the same partition.

## 6. Spring Kafka configuration sketch

Illustrative configuration; exact transaction manager and listener-container setup depends on the Spring Kafka version and application design.

```yaml
spring:
  kafka:
    producer:
      transaction-id-prefix: payment-risk-${INSTANCE_ID}-
      properties:
        enable.idempotence: true
        acks: all
    consumer:
      enable-auto-commit: false
      properties:
        isolation.level: read_committed
```

Spring Kafka can use a `KafkaTransactionManager` and transaction-capable listener container. When using a transactional listener container, follow the version-specific Spring Kafka guidance for offset handling and producer factory configuration. Do not combine manual offset commits with container-managed transactional offsets unless the design explicitly requires it.

A transaction ID prefix must be unique among concurrently running application instances. The framework typically appends a suffix to create producer IDs for transactional producers.

## 7. What exactly-once does not cover

Kafka transactions do not atomically include:
- SQL database commits
- Redis writes
- REST/gRPC calls
- External payment gateways
- Emails, SMS or notifications
- Files or object storage

Example: a consumer charges a card through an external gateway and then commits its Kafka offset. A crash after the charge but before offset commit can cause the charge request to be repeated. Kafka cannot roll back the external charge.

Use business-level controls:
- An idempotency key such as `paymentId` or a unique operation ID accepted by the downstream system.
- A database unique constraint or inbox/processed-message table.
- Transactional outbox for reliable database state + event publication.
- Reconciliation for uncertain external outcomes.
- Explicit state machines for payment lifecycle transitions.

See [external-side-effects.mmd](diagrams/external-side-effects.mmd).

## 8. Banking design patterns

### Kafka-to-Kafka processing
For `payment-authorized` → fraud evaluation → `payment-risk-evaluated`, a Kafka transaction can atomically publish the result and commit the consumed offsets. Downstream consumers should use `read_committed`.

### Database update plus event publication
Use the transactional outbox:
1. In one database transaction, update the payment row and insert an outbox row.
2. A relay or CDC connector publishes the outbox event to Kafka.
3. Consumers deduplicate using a stable event/operation ID.

This avoids a dual-write gap between the database and Kafka. The relay may publish more than once, so consumers still need idempotency.

### External payment gateway
Pass a stable idempotency key to the gateway if supported. Persist request state and reconcile timeouts/unknown outcomes. Do not claim Kafka EOS makes the gateway invocation exactly once.

## 9. Operational considerations

- Set transaction timeout based on bounded processing time, not an arbitrarily large value.
- Monitor transaction aborts, fencing errors, transaction duration and consumer lag.
- Keep transactions reasonably small to avoid holding back LSO.
- Use `read_committed` for consumers that must ignore aborted records.
- Ensure broker transaction-state log settings and replication are production-ready.
- Test broker restart, producer restart, rebalance, timeout and application crash at every transaction boundary.
- Avoid sharing a transactional ID across concurrently active producers.
- Ensure producer and consumer configuration is consistent across environments.

## 10. Interview questions

1. What problem do Kafka transactions solve?
2. How are idempotent producers different from transactional producers?
3. Why must consumed offsets be sent to the transaction?
4. What happens if the application crashes before `commitTransaction()`?
5. What is the difference between `read_committed` and `read_uncommitted`?
6. What is the purpose of `transactional.id` and producer fencing?
7. Why can a long-running transaction affect consumer visibility?
8. Does Kafka exactly-once guarantee exactly-once database updates? Why not?
9. How would you design payment processing when a downstream gateway may time out?
10. When would you choose outbox/inbox instead of relying on Kafka transactions?

## Architect's checklist

- [ ] Confirm the workflow is Kafka-to-Kafka before claiming EOS.
- [ ] Enable producer idempotence and configure transactional IDs correctly.
- [ ] Include consumed offsets in the transaction.
- [ ] Disable auto-commit in transactional consume-process-produce flows.
- [ ] Use `read_committed` where aborted output must remain invisible.
- [ ] Bound transaction duration and batch size.
- [ ] Use idempotency/inbox/outbox for external side effects.
- [ ] Test crashes, rebalances, fencing and timeouts.
- [ ] Document the exact guarantee and its boundary.

## Exercises

Complete [exercises/README.md](exercises/README.md).
