# 07 — Replication, ISR and Fault Tolerance

## Learning objectives

- Explain leader/follower replication for Kafka partitions.
- Understand replication factor, ISR, high watermark, and leader election.
- Explain what happens when brokers fail or replicas fall behind.
- Understand the trade-offs among availability, durability, and consistency.
- Design failure handling for banking event streams.

## 1. Replication fundamentals

Kafka partitions can have multiple replicas distributed across brokers. One replica is the leader for client reads and writes under the applicable configuration; followers fetch data from the leader.

```mermaid
flowchart LR
  P[Producer] --> L["Broker 1: Leader"]
  L --> F1["Broker 2: Follower"]
  L --> F2["Broker 3: Follower"]
  C[Consumer] --> L
```

A replication factor of 3 means three replicas for each partition. Place replicas across independent brokers and, where supported, racks or availability zones to reduce correlated failures.

## 2. Replication factor

Replication factor controls how many copies of each partition Kafka maintains.

| Replication factor | Copies | General implication |
|---|---:|---|
| 1 | 1 | No replica redundancy for that partition |
| 2 | 2 | Can tolerate some single-replica failures, depending on policy |
| 3 | 3 | Common starting point for durable production topics |

Replication factor alone does not define the write durability guarantee. Producer acknowledgements, ISR membership, `min.insync.replicas`, broker placement, and failure policy all matter.

## 3. ISR — In-Sync Replicas

The ISR is the set of replicas considered sufficiently caught up with the leader according to Kafka's replication rules.

Important terms:

- **Leader:** replica currently serving writes for the partition.
- **Follower:** replica fetching records from the leader.
- **ISR:** replicas currently eligible under the in-sync criteria.
- **Under-replicated partition:** a partition with fewer in-sync replicas than its replication factor.
- **Offline partition:** a partition without an available leader.

Monitor ISR shrink/expand events, under-replicated partitions, and offline partitions.

## 4. `acks=all` and `min.insync.replicas`

These settings work together.

Example policy for a topic with replication factor 3:

```properties
# Topic configuration
min.insync.replicas=2
```

Producer:

```properties
acks=all
enable.idempotence=true
```

With this policy, a write requiring `acks=all` fails if the ISR is smaller than the configured minimum. This favors the configured durability requirement over accepting writes with too few in-sync replicas.

Do not interpret `acks=all` as waiting for every configured replica regardless of ISR. It refers to the current ISR, subject to the minimum ISR policy.

## 5. High watermark and consumer visibility

Kafka uses replication progress to determine which records are considered committed for consumers under normal read behavior. The high watermark is an important boundary: consumers using `read_uncommitted` can see records below the log end offset, while records beyond the high watermark are not generally visible as committed data to consumers.

For transactional topics, `read_committed` adds transaction-commit filtering and is distinct from replication acknowledgement.

## 6. Leader election and broker failure

When a leader broker fails, Kafka's controller coordinates a new leader election from eligible replicas according to the configured election policy and current replica state.

```mermaid
sequenceDiagram
  participant P as Producer
  participant L as Broker 1 Leader
  participant F as Broker 2 Follower
  participant K as Controller
  P->>L: Produce records
  L->>F: Replicate records
  Note over L: Broker 1 becomes unavailable
  K->>F: Elect eligible replica
  F-->>P: New leader accepts writes
```

Clients may experience temporary errors during leadership change and should use appropriate retry behavior. Applications must also tolerate transient unavailability.

## 7. Clean versus unclean leader election

- **Clean leader election:** elect an eligible in-sync replica. This protects acknowledged data according to the configured replication guarantees.
- **Unclean leader election:** may elect a replica that is not in the ISR when no ISR replica is available. This can restore availability but risks data loss.

For critical financial events, unclean leader election is generally a high-risk trade-off and should not be enabled casually. Follow platform policy and validate the exact broker setting for your Kafka version.

## 8. Replica lag and ISR shrink

A follower may fall behind because of:

- Network saturation or packet loss
- Disk I/O pressure
- Broker CPU pressure
- Excessive produce/fetch traffic
- Broker restarts or long pauses
- Uneven partition leadership

Investigate broker health, network, disk, request latency, replica fetch metrics, and partition distribution. Do not treat every ISR shrink as a reason to increase replication factor; identify the bottleneck first.

## 9. Banking example: durable payment events

Possible starting design to evaluate:

- Three or more brokers across independent failure domains.
- Topic replication factor 3.
- `min.insync.replicas=2`.
- Producer `acks=all` and idempotence enabled.
- Consumer processing idempotent, with explicit offset commit policy.
- Alerts for offline partitions, under-replicated partitions, ISR shrink, and producer failures.
- Tested broker-loss and recovery procedures.

These are design starting points, not universal values. Validate broker count, rack/AZ placement, throughput, storage, and availability objectives.

## 10. Availability versus durability

If replicas are unavailable, a strict minimum ISR policy may reject writes. This is an intentional trade-off: the system avoids acknowledging writes without the required in-sync replica set.

Architects should agree with business owners whether a given event stream prioritizes:
- Avoiding loss of acknowledged events,
- Continued write availability during replica failures,
- Or a defined balance based on event criticality.

For payment/ledger events, define the failure policy explicitly rather than weakening durability settings to hide an outage.

## 11. Common interview questions

1. What is a Kafka replication factor?
2. What is ISR?
3. Does `acks=all` mean all configured replicas?
4. How does `min.insync.replicas` affect producer writes?
5. What happens when a partition leader fails?
6. What is an under-replicated partition?
7. What is the risk of unclean leader election?
8. What is the high watermark?
9. How can a follower fall out of ISR?
10. How would you design a durable payment-events topic?

## 12. Hands-on exercises

- Draw a topic with replication factor 3 across three brokers.
- Explain the behavior when one follower becomes unavailable.
- Explain the write outcome when ISR falls below `min.insync.replicas`.
- Compare clean and unclean leader election.
- Create a broker-failure runbook for a payment topic.
- Identify metrics that reveal replica lag and offline partitions.
- Explain why replication is not a backup or disaster recovery strategy.

## Solution Architect checklist

- Choose replication factor based on failure-domain design.
- Place replicas across independent racks/AZs where supported.
- Set `min.insync.replicas` and producer acknowledgements together.
- Define clean/unclean leader election policy.
- Monitor ISR, under-replicated and offline partitions.
- Test broker restart, leader loss, and replica recovery.
- Define capacity headroom for replica catch-up and broker replacement.
- Document availability versus durability trade-offs.
- Keep backup and DR plans separate from in-cluster replication.

## Further reading

- [Kafka design documentation](https://kafka.apache.org/documentation/#design)
- [Broker configuration reference](https://kafka.apache.org/documentation/#brokerconfigs)
- [Topic configuration reference](https://kafka.apache.org/documentation/#topicconfigs)

## Next section

**08 — Performance and Tuning**
