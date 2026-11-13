# 01 — Kafka Fundamentals and Architecture

## Learning objectives

By the end of this section, you should be able to:

- Explain what Kafka is and which problems it solves.
- Describe brokers, topics, partitions, offsets, producers, and consumers.
- Explain Kafka's distributed log model and why partitions enable parallelism.
- Distinguish Kafka from a traditional message queue at an architectural level.
- Design a basic event-driven flow for a banking transaction.
- Discuss durability, ordering, scalability, and failure trade-offs.

## 1. What is Apache Kafka?

Apache Kafka is a distributed event-streaming platform. Applications publish records to Kafka, Kafka stores them in partitioned, replicated logs, and consumer applications read those records independently.

Kafka is commonly used for:

- Asynchronous communication between services
- Event-driven microservice architectures
- Real-time data pipelines and analytics
- Audit and business-event distribution
- Streaming transformations and enrichment
- Integration between operational systems

Kafka is not simply a point-to-point queue. Records are retained according to topic policy, and multiple consumer groups can read the same event stream independently.

## 2. Core architecture

```mermaid
flowchart LR
    P1[Payment Service] -->|publish event| T
    P2[Account Service] -->|publish event| T
    subgraph K[Kafka Cluster]
      B1[Broker 1]
      B2[Broker 2]
      B3[Broker 3]
      T[(Topic: payment-events)]
      B1 --- T
      B2 --- T
      B3 --- T
    end
    T --> C1[Fraud Detection]
    T --> C2[Notification Service]
    T --> C3[Data Platform]
```

Conceptually, a Kafka cluster consists of brokers that host topic partitions. Producers write records; consumers fetch records. The cluster coordinates partition leadership and replication.

## 3. Core building blocks

| Component | Meaning | Practical responsibility |
|---|---|---|
| Broker | A Kafka server | Stores and serves partition data |
| Cluster | Multiple brokers working together | Capacity, availability and replication |
| Topic | Named event stream | Logical category such as `payment-events` |
| Partition | Ordered, append-only log within a topic | Parallelism and ordering scope |
| Record | Key, value, timestamp and optional headers | The event being transported |
| Producer | Client that publishes records | Sends events to topic partitions |
| Consumer | Client that reads records | Processes events |
| Consumer group | Consumers sharing a group ID | Distributes partition work |
| Offset | Position of a record in a partition | Tracks consumer progress |
| Replication | Copies of partitions on brokers | Fault tolerance and durability |

## 4. Topic and partition mental model

A topic is split into partitions. Each partition is an ordered sequence of records. Ordering is guaranteed within a partition, not globally across every partition in a topic.

```mermaid
flowchart TB
  subgraph Topic["Topic: payment-events"]
    subgraph P0["Partition 0"]
      A0["offset 0: payment-101"]
      A1["offset 1: payment-104"]
      A2["offset 2: payment-107"]
    end
    subgraph P1["Partition 1"]
      B0["offset 0: payment-102"]
      B1["offset 1: payment-105"]
    end
    subgraph P2["Partition 2"]
      C0["offset 0: payment-103"]
      C1["offset 1: payment-106"]
    end
  end
```

Important implications:

- A partition is the unit of ordering and parallel consumption.
- A record's offset is local to its partition.
- Increasing partition count can increase parallelism, but it is not a free operation.
- A consumer group can have at most one active consumer assigned to a given partition at a time.

## 5. Banking example: payment lifecycle

Suppose a payment service accepts a transfer. It commits the payment state in its database and publishes a `PaymentInitiated` event. Downstream services independently consume the event.

```mermaid
sequenceDiagram
    participant API as Payment API
    participant DB as Payment DB
    participant K as Kafka
    participant F as Fraud Service
    participant N as Notification Service
    participant L as Ledger Service

    API->>DB: Persist payment
    DB-->>API: Commit
    API->>K: Publish PaymentInitiated
    K-->>API: Broker acknowledgement
    K-->>F: Event available
    K-->>N: Event available
    K-->>L: Event available
    F->>F: Evaluate risk
    N->>N: Send notification
    L->>L: Apply ledger workflow
```

This diagram illustrates the event distribution model, not a complete atomic database-plus-Kafka transaction. A production service must address the dual-write problem, commonly with the transactional outbox pattern. That pattern is covered in the hands-on examples roadmap.

### Example event

```json
{
  "eventId": "evt-8f32a1",
  "eventType": "PaymentInitiated",
  "paymentId": "PAY-2026-000104",
  "accountId": "ACC-100045",
  "amount": 12500.00,
  "currency": "INR",
  "occurredAt": "2026-11-07T10:15:30Z"
}
```

Treat event schemas as contracts. In production, define schema compatibility rules, protect sensitive fields, and avoid publishing unnecessary personal or account data.

## 6. Kafka versus a traditional message queue

| Dimension | Kafka | Traditional queue (general pattern) |
|---|---|---|
| Consumption model | Consumers track offsets in retained logs | Often messages are removed/acknowledged from a queue |
| Multiple subscribers | Independent consumer groups can replay the same topic | Often requires topics/subscriptions or fan-out configuration |
| Replay | Natural through offset management and retention | Depends on broker/product and queue design |
| Ordering | Within a partition | Depends on queue and competing-consumer configuration |
| Scaling | Partition-based parallelism | Depends on queue topology and broker implementation |
| Typical use | Event streams, integration, pipelines | Task distribution and work queues |

This is a conceptual comparison; specific queue products have different capabilities and semantics.

## 7. Why teams choose Kafka

- **Decoupling:** producers do not need direct knowledge of every downstream consumer.
- **Replayability:** consumers can reprocess retained records when business logic changes.
- **Scalability:** partitions allow work to be distributed.
- **Durability:** replicated logs can survive broker failures when configured correctly.
- **Multiple views:** independent consumer groups can build separate projections from the same events.

Kafka does not automatically guarantee that application processing is exactly once. Consumer idempotency, offset commits, retries, and external database writes must be designed carefully.

## 8. Architecture decisions to understand

1. **Event boundaries:** publish business facts, not merely internal database mutations.
2. **Partition key:** choose a key that balances distribution with required ordering. For account-level ordering, an account identifier may be appropriate, but hot accounts can create skew.
3. **Retention:** choose time/size retention based on replay, compliance, and storage needs.
4. **Replication:** choose replication factor and producer acknowledgement settings based on durability requirements.
5. **Consumer behavior:** design for retries, duplicate delivery, idempotency, and poison messages.
6. **Schema evolution:** make compatibility an explicit contract.
7. **Security:** use authentication, authorization, encryption in transit, and controlled network access.
8. **Observability:** monitor consumer lag, throughput, request latency, under-replicated partitions, and broker health.

## 9. Common interview questions

### Q1. What is Kafka?

Kafka is a distributed event-streaming platform that stores records in partitioned logs and allows producer and consumer applications to exchange and process event streams.

### Q2. Is Kafka a queue or a publish-subscribe system?

It supports publish-subscribe through topics and independent consumer groups. A consumer group can also distribute work among its members, which resembles competing consumers.

### Q3. What is the difference between a topic and a partition?

A topic is a logical event stream. A partition is an ordered log segment of that topic and is the unit used for ordering, replication, and parallelism.

### Q4. Does Kafka guarantee ordering?

Kafka guarantees ordering within a partition. If related events must be ordered, publish them with the same key so they are routed to the same partition, subject to partitioning configuration.

### Q5. Can two consumer groups read the same event?

Yes. Each consumer group maintains its own offsets and can independently consume the same retained records.

### Q6. Does Kafka delete a message after a consumer reads it?

No. Consumers advance offsets; records remain available according to retention and cleanup policies.

### Q7. What happens if consumers are slower than producers?

Consumer lag grows. Investigate processing time, downstream dependencies, partition count, consumer parallelism, batch settings, and broker/client metrics before scaling blindly.

### Q8. How would you use Kafka in a payment platform?

Publish domain events such as `PaymentInitiated`, `PaymentValidated`, and `PaymentCompleted`. Separate consumer groups can handle fraud checks, notifications, ledger processing, and analytics. Design idempotency, ordering, retries, reconciliation, and auditability explicitly.

## 10. Hands-on exercises

- Draw a Kafka cluster with three brokers and a topic containing three partitions.
- Explain how a payment event is distributed to three independent consumer groups.
- Explain why two events for the same account may need the same partition key.
- Describe what happens when one broker hosting a partition leader becomes unavailable.
- Explain how a consumer resumes after a restart.
- List the metrics you would monitor for a payment-event pipeline.
- Explain how you would avoid losing an event when a service writes to a database and publishes to Kafka.

## 11. Solution Architect checklist

Before approving a Kafka-based design, ask:

- What business event is being published and who owns its schema?
- What ordering guarantee does the business require?
- What key will determine partition placement?
- What throughput and event-size assumptions drive partition sizing?
- What retention and replay window are required?
- What durability and availability targets apply?
- How are duplicates, retries, and poison messages handled?
- How are schema changes rolled out safely?
- How are credentials, ACLs, encryption, and network boundaries managed?
- What are the consumer-lag alerts, recovery procedures, and operational ownership?

## Further reading

- [Apache Kafka documentation](https://kafka.apache.org/documentation/)
- [Kafka quickstart](https://kafka.apache.org/quickstart)
- [Kafka design documentation](https://kafka.apache.org/documentation/#design)

## Next section

**02 — Topics, Partitions, Offsets and Replication**
