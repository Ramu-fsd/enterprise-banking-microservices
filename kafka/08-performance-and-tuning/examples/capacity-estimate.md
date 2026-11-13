# Kafka Capacity Estimate — Illustrative Payment Workload

## Inputs

| Input | Assumption |
|---|---:|
| Peak event rate | 25,000 events/sec |
| Average serialized event size | 2 KB |
| Retention | 7 days |
| Replication factor | 3 |

## First-order peak ingress

```text
25,000 events/sec × 2 KB/event
= 50,000 KB/sec
≈ 50 MB/sec (decimal approximation)
```

## First-order retained payload

```text
25,000 events/sec × 2 KB × 86,400 sec/day × 7 days
= 30,240,000,000 KB
≈ 30.24 TB raw payload (decimal units)
```

This deliberately conservative calculation assumes peak rate continuously for seven days. A realistic model should use the measured average rate over the retention window, not peak rate unless that is the intended design envelope.

With replication factor 3, a simplified replicated payload estimate would be about 90.72 TB before compression and storage overhead. This is not a disk sizing recommendation.

## Missing inputs for production sizing

- Average/peak rate profile over the retention period
- Actual event-size distribution
- Measured compression ratio
- Replication and cross-zone placement overhead
- Segment/index and filesystem overhead
- Broker failure and recovery headroom
- Consumer traffic and retention cleanup behavior
- Storage performance/IOPS and throughput constraints

Record assumptions explicitly and validate them with load tests.
