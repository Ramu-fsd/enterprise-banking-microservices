# 04 — Consumers, Consumer Groups and Rebalancing

## Learning objectives

- Explain how Kafka consumers fetch and process records.
- Understand consumer groups, partition assignment, and offsets.
- Distinguish auto-commit from manual commit strategies.
- Understand rebalances, heartbeats, polling, and failure recovery.
- Design consumer processing for banking workloads.

## 1. Consumer architecture

A consumer subscribes to one or more topics, fetches records from partition leaders, processes them, and periodically commits offsets for its consumer group.

```mermaid
flowchart LR
  T[Kafka topic partitions] --> C[Kafka Consumer]
  C --> P[Application processing]
  P --> DB[(Business database)]
  C --> O[Offset commit]
  O --> G[Group coordinator]
```

The consumer's offset commit and the application's external side effect are separate operations unless an appropriate transactional design is used.

## 2. Consumer groups

A consumer group is a set of consumers that cooperate to consume subscribed topic partitions. Kafka assigns each partition to one active consumer within a group at a time.

Example: a topic has six partitions.

```mermaid
flowchart TB
  T["payment-events: P0 P1 P2 P3 P4 P5"]
  T --> G["Consumer group: fraud-service"]
  G --> C1["Consumer 1: P0, P1"]
  G --> C2["Consumer 2: P2, P3"]
  G --> C3["Consumer 3: P4, P5"]
  T --> G2["Consumer group: notification-service"]
  G2 --> N1["Independent group offsets"]
```

Different consumer groups independently read the same topic. Within one group, adding consumers can increase parallelism up to the number of assigned partitions.

## 3. Consumer lifecycle

1. Create a consumer with a `group.id`.
2. Subscribe to one or more topics.
3. Poll for records.
4. Process records.
5. Commit offsets according to the chosen strategy.
6. Continue polling and handle partition assignment/revocation.
7. Close the consumer cleanly during shutdown.

Kafka consumers are not generally thread-safe. A common design is one consumer per consumer thread, with controlled worker handoff if processing is parallelized.

## 4. Important consumer configurations

| Property | Purpose | Consideration |
|---|---|---|
| `bootstrap.servers` | Initial broker addresses | Provide multiple brokers |
| `group.id` | Consumer group identity | Stable identity per logical application group |
| `key.deserializer` | Key decoding | Must match producer serialization |
| `value.deserializer` | Value decoding | Validate schema and payload |
| `enable.auto.commit` | Periodic background offset commits | Simpler, but may commit before processing is safely complete |
| `auto.commit.interval.ms` | Auto-commit interval | Relevant when auto commit is enabled |
| `auto.offset.reset` | Behavior when no valid committed offset exists | `earliest`, `latest`, or `none`; not a reset of existing committed offsets |
| `max.poll.records` | Maximum records returned per poll | Balance processing time and batch size |
| `max.poll.interval.ms` | Maximum delay between polls before the consumer is considered failed | Must account for processing time |
| `session.timeout.ms` | Session failure detection interval | Coordinate with broker heartbeat settings |
| `heartbeat.interval.ms` | Heartbeat cadence | Typically lower than session timeout |
| `fetch.min.bytes` | Minimum data desired per fetch | Throughput/latency trade-off |
| `fetch.max.wait.ms` | Maximum wait for fetch minimum | Latency trade-off |
| `partition.assignment.strategy` | Assignment strategy | Eager/cooperative behavior depends on strategy and client version |

Check exact defaults and supported values against the Kafka client version deployed.

## 5. Offset commit strategies

### Auto commit

With `enable.auto.commit=true`, the client commits offsets periodically in the background. It is easy to configure, but can result in records being considered consumed before application processing has safely completed.

### Manual commit

With `enable.auto.commit=false`, the application controls when offsets are committed.

```properties
enable.auto.commit=false
```

Spring Kafka can use acknowledgement modes such as record or batch acknowledgement. Select the mode based on processing and error-handling requirements.

### Commit after processing

For a simple sequential consumer, the conceptual order is:

```text
poll records
process record successfully
commit the next offset
```

If a process crashes after the business side effect but before the offset commit, the record can be delivered again. Therefore, consumer processing should be idempotent.

If an offset is committed before the business side effect completes, a crash can cause the record to be skipped on restart. Avoid this ordering when loss is unacceptable.

## 6. Rebalancing

A rebalance occurs when Kafka redistributes partitions among consumers in a group. Common triggers include:

- A consumer joins or leaves the group.
- A consumer fails or stops polling within configured limits.
- Topic partition count changes.
- Subscription changes.

During a rebalance, partition ownership changes. Depending on the assignment protocol and strategy, consumption may pause while assignments are recalculated.

```mermaid
sequenceDiagram
  participant C1 as Consumer 1
  participant C2 as Consumer 2
  participant G as Group Coordinator
  C1->>G: Join group
  C2->>G: Join group
  G-->>C1: Assign P0, P1
  G-->>C2: Assign P2, P3
  Note over C2: Consumer 3 joins
  C2->>G: Rejoin group
  G-->>C1: New assignment P0, P1
  G-->>C2: New assignment P2
  G-->>C2: New consumer gets P3
```

The diagram is conceptual; actual protocol messages and assignment depend on Kafka version and group protocol.

## 7. Polling, heartbeats and processing time

- `poll()` drives fetching and group membership progress.
- Heartbeats indicate that a consumer is alive as part of group membership.
- `max.poll.interval.ms` bounds the time between poll invocations for a consumer processing records.
- Long blocking processing can cause the consumer to be removed from the group and trigger a rebalance.

Mitigations include bounded processing batches, appropriate `max.poll.records`, moving work to a carefully designed worker pool, and pausing/resuming partitions where appropriate. Parallel processing must preserve per-partition ordering if the business requires it.

## 8. Banking example: fraud consumer

A fraud service consumes `payment-events`.

- It belongs to consumer group `fraud-service`.
- Its partitions are distributed across instances.
- It validates each event and evaluates risk.
- It writes a decision to its own datastore.
- It commits offsets only according to a deliberate processing/error policy.
- It handles duplicate delivery using a stable event ID or business key.

A separate `notification-service` group can consume the same event stream without sharing fraud-service offsets.

## 9. Spring Boot consumer configuration

```yaml
spring:
  kafka:
    bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}
    consumer:
      group-id: fraud-service
      enable-auto-commit: false
      auto-offset-reset: earliest
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      max-poll-records: 100
      properties:
        max.poll.interval.ms: 300000
        session.timeout.ms: 45000
        heartbeat.interval.ms: 15000
```

This is an illustrative baseline, not a complete production configuration. Configure error handling, deserialization, retry/DLT strategy, security, metrics, and listener acknowledgement behavior deliberately.

## 10. Common interview questions

1. What is a consumer group?
2. Can two consumers in one group read the same partition at the same time?
3. Can two different groups consume the same topic?
4. What is the difference between auto commit and manual commit?
5. What does `auto.offset.reset` do?
6. What causes a rebalance?
7. What is the difference between `session.timeout.ms` and `max.poll.interval.ms`?
8. Why should consumer processing be idempotent?
9. What happens if processing succeeds but offset commit fails?
10. How do you safely scale consumers?

## 11. Hands-on exercises

- Draw partition assignment for six partitions and three consumers.
- Add a fourth consumer and explain the new assignment.
- Compare auto-commit and manual-commit failure windows.
- Design a consumer that writes a fraud decision to a database.
- Explain how you would handle a slow downstream API without repeatedly triggering rebalances.
- Describe how a second consumer group independently reads the same payment topic.

## Solution Architect checklist

- Define consumer group ownership and scaling model.
- Choose offset commit behavior based on business side effects.
- Make processing idempotent.
- Set polling and heartbeat timeouts based on measured processing time.
- Define partition assignment and rebalance expectations.
- Plan retry and dead-letter handling.
- Monitor lag, processing latency, commit failures, rebalances, and failed records.
- Test graceful shutdown and restart recovery.

## Further reading

- [Kafka consumer configuration reference](https://kafka.apache.org/documentation/#consumerconfigs)
- [KafkaConsumer API](https://kafka.apache.org/documentation/#consumerapi)

## Next section

**05 — Message Ordering and Partition Key Strategy**
