# 02 — Topics, Partitions, Offsets and Replication

## Learning objectives

After this section, you should be able to explain how Kafka organizes records, distributes partitions across brokers, tracks consumer progress, and protects data through replication.

## 1. Topics

A topic is a named, logical stream of records. Producers write records to a topic; consumers subscribe to it. A topic is divided into partitions.

Example topic names for a banking platform:

- `payment-events`
- `account-events`
- `fraud-alerts`
- `customer-notifications`

Naming conventions should be consistent, domain-oriented, and governed. Avoid creating a topic for every individual customer or transaction.

## 2. Partitions

A partition is an ordered, append-only log. Each record receives an offset within its partition.

```mermaid
flowchart TB
  T["Topic: payment-events"]
  T --> P0["Partition 0"]
  T --> P1["Partition 1"]
  T --> P2["Partition 2"]
  P0 --> A["0 → 1 → 2 → 3"]
  P1 --> B["0 → 1 → 2 → 3"]
  P2 --> C["0 → 1 → 2 → 3"]
```

Key points:

- Ordering is guaranteed within a partition, not across all partitions in a topic.
- Partitions enable consumers in a group to process records in parallel.
- A partition is assigned to at most one active consumer in a consumer group at a time.
- More partitions increase potential parallelism but also add operational and resource overhead.
- Partition count should be designed using throughput, consumer parallelism, ordering requirements, and future growth.

### Partition key

A producer may supply a key. The partitioner uses it to select a partition. With the standard keyed partitioning behavior, records with the same key are routed consistently while the partition count and partitioning configuration remain unchanged.

For account-level ordering, `accountId` can be a suitable key. However, a very active account may create a hot partition. Choose the key based on the business ordering boundary and expected traffic distribution.

## 3. Offsets

An offset is the position of a record within one partition. Offsets are not global topic sequence numbers.

```text
payment-events / partition 0
offset:  0       1       2       3       4       5
record: P-101   P-104   P-107   P-109   P-112   P-115
                         ^
                  consumer position
```

A consumer group stores progress for each partition. A committed offset is used as the restart position according to the consumer's configured offset-reset and commit behavior.

Important distinctions:

- Current position: where the consumer is currently reading.
- Committed offset: progress stored for recovery.
- Offset lag: difference between the log end position and the consumer group's progress, interpreted per partition.

Do not assume that an offset is a count of successfully completed business transactions. Application processing and offset commit ordering matter.

## 4. Replication

Kafka replicates partitions across brokers. One replica is the leader for client reads/writes under the applicable configuration; follower replicas replicate the leader's log.

```mermaid
flowchart LR
  subgraph Brokers
    B1["Broker 1"]
    B2["Broker 2"]
    B3["Broker 3"]
  end
  B1 -->|"leader: partition 0"| L["Partition 0"]
  L -->|"replication"| F1["Follower replica"]
  L -->|"replication"| F2["Follower replica"]
  F1 --- B2
  F2 --- B3
```

A replication factor of 3 means three replicas of each partition, placed across brokers when the cluster has sufficient eligible brokers and placement rules allow it.

Replication improves fault tolerance, but it does not replace backups, disaster recovery, or correct producer acknowledgement settings.

## 5. ISR — In-Sync Replicas

The ISR is the set of replicas considered sufficiently caught up with the leader under Kafka's replication rules.

Architectural considerations:

- `min.insync.replicas` defines the minimum number of ISR replicas required for writes when the producer uses `acks=all`.
- If the ISR count falls below the configured minimum, writes can fail rather than accepting a write with insufficient replication.
- Replication factor, `acks`, `min.insync.replicas`, and failure-domain placement must be considered together.
- Monitor under-replicated partitions and offline partitions.

Illustrative durability configuration for a topic with replication factor 3:

```properties
# Topic-level example; confirm cluster policy before applying
replication.factor=3
min.insync.replicas=2
```

Producer-side acknowledgement is configured separately:

```properties
acks=all
enable.idempotence=true
```

These settings are examples, not a universal production profile. Validate against the Kafka version, broker configuration, throughput target, and availability requirements.

## 6. Leader election and broker failure

If a partition leader becomes unavailable, Kafka can elect an eligible replica as the new leader, subject to the cluster's replication and election configuration.

```mermaid
sequenceDiagram
  participant P as Producer
  participant L as Broker 1 (Leader)
  participant F as Broker 2 (Follower)
  participant C as Controller
  P->>L: Write records
  L->>F: Replicate records
  Note over L: Broker 1 fails
  C->>F: Elect eligible replica
  F-->>P: New leader serves writes
```

The exact behavior depends on the cluster mode, leader-election policy, ISR state, and client retry configuration. Unclean leader election can risk data loss and should be an explicit operational decision.

## 7. Consumer groups and partition assignment

For a topic with six partitions:

- One consumer in a group can own all six partitions.
- Three consumers can typically own two partitions each.
- Six consumers can typically own one partition each.
- More than six consumers in the same group means some consumers will be idle for this topic.

Other consumer groups can independently read the same topic.

```mermaid
flowchart TB
  T["Topic with 6 partitions"]
  T --> CG["Consumer Group: fraud-service"]
  CG --> C1["Consumer 1: P0, P1"]
  CG --> C2["Consumer 2: P2, P3"]
  CG --> C3["Consumer 3: P4, P5"]
  T --> NG["Consumer Group: notification-service"]
  NG --> N1["Independent offsets and consumption"]
```

## 8. Practical banking design

Requirement: process account events in order for each account, while scaling processing across many accounts.

Possible design:

- Topic: `account-events`
- Key: `accountId`
- Value: versioned account domain event
- Replication factor: 3, subject to broker count and failure-domain layout
- Consumer groups: separate groups for ledger projection, fraud analytics, and notifications
- Consumer behavior: idempotent processing and deliberate offset commit strategy
- Operations: alert on consumer lag, under-replicated partitions, and offline partitions

Trade-offs:

- Account key supports per-account ordering.
- A hot account can concentrate traffic on one partition.
- Increasing partition count can change key-to-partition mapping for common partitioners; plan such changes carefully.
- Independent consumer groups isolate progress, but they do not isolate broker capacity.

## 9. Troubleshooting checklist

| Symptom | Investigate |
|---|---|
| Consumer lag grows | Processing latency, downstream calls, partition count, consumer count, rebalances |
| Uneven partition traffic | Key distribution, hot keys, custom partitioner behavior |
| Under-replicated partitions | Broker health, network, disk I/O, replication throughput |
| Offline partitions | Broker availability, controller logs, replica placement |
| Writes fail with insufficient replicas | ISR count, `min.insync.replicas`, `acks` |
| Ordering issue | Key selection, partition assignment, concurrent processing, retries |

## 10. Interview questions

1. Is an offset unique across a topic?
2. What is the relationship between partition count and consumer parallelism?
3. Can two consumers in the same group read the same partition concurrently?
4. What is a hot partition and how would you mitigate it?
5. What is the difference between replication factor and ISR?
6. What does `acks=all` mean, and how does `min.insync.replicas` affect it?
7. What happens when a partition leader fails?
8. Why can increasing partition count affect key ordering assumptions?
9. What is consumer lag and how do you investigate it?
10. Why is replication not a substitute for backup and disaster recovery?

## 11. Hands-on exercises

- Design a topic with six partitions for payment events.
- Assign partitions to three consumers in one consumer group.
- Explain how a second consumer group reads the same topic independently.
- Propose a partition key for account-level ordering and identify its risks.
- Define a durability policy for replication factor 3.
- Explain the effect of ISR shrinking below `min.insync.replicas`.
- Create a failure-mode table for leader broker loss.

## Solution Architect review

Document these decisions before production:

- Topic ownership and naming
- Partition count and growth assumptions
- Key choice and ordering boundary
- Replication factor and failure-domain placement
- Producer acknowledgement policy
- Minimum ISR policy
- Retention and replay needs
- Consumer group sizing and lag SLO
- Partition expansion/change procedure
- Backup, DR, and recovery objectives

## Next section

**03 — Producers and Producer Configurations**
