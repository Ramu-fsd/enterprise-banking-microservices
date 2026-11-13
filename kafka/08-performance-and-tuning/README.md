# 08 — Kafka Performance and Tuning

## Learning objectives

- Understand Kafka throughput, latency, and end-to-end processing capacity.
- Tune producer batching, compression, buffering, and acknowledgements.
- Tune consumer fetch, polling, processing, and parallelism.
- Identify broker, disk, network, CPU, and partition bottlenecks.
- Build a measurement-driven capacity and performance plan.

## 1. Performance dimensions

Kafka performance is not one number. Define the workload and its SLOs:

| Dimension | Meaning | Example measurement |
|---|---|---|
| Throughput | Records or bytes processed per unit time | records/sec, MB/sec |
| Produce latency | Time from send to broker acknowledgement | p50/p95/p99 |
| Consume latency | Time from event availability to consumer processing | end-to-end lag/latency |
| Consumer lag | Difference between log end and consumer progress | records per partition/group |
| Availability | Ability to continue serving within failure policy | service availability |
| Resource efficiency | CPU, memory, disk and network use | utilization and saturation |

Always benchmark representative event sizes, key distributions, replication settings, and consumer processing behavior.

## 2. Producer tuning

| Property | Tuning direction | Trade-off |
|---|---|---|
| `batch.size` | Larger batches can improve throughput | More memory and possible latency |
| `linger.ms` | A small delay can allow more records to batch | Adds intentional latency |
| `compression.type` | Compress batches to reduce network/disk bytes | CPU cost and payload-dependent ratio |
| `buffer.memory` | Larger buffer can absorb bursts | More producer memory |
| `acks` | Stronger acknowledgement policy improves durability | Additional latency and possible write rejection |
| `max.in.flight.requests.per.connection` | More concurrent requests can improve throughput | Ordering/retry considerations; respect idempotence constraints |

Example starting point for a benchmark, not a universal production profile:

```properties
batch.size=65536
linger.ms=5
compression.type=zstd
buffer.memory=67108864
acks=all
enable.idempotence=true
```

Tune one variable at a time, preserve durability requirements, and compare p50/p95/p99 latency and throughput.

## 3. Consumer tuning

| Property | Tuning direction | Trade-off |
|---|---|---|
| `fetch.min.bytes` | Larger values can improve batching | More wait/latency |
| `fetch.max.wait.ms` | Controls fetch wait for minimum data | Latency versus batching |
| `max.poll.records` | Controls records returned per poll | Larger processing batches can delay next poll |
| `max.partition.fetch.bytes` | Per-partition fetch size | Memory and large-record considerations |
| `fetch.max.bytes` | Overall fetch response target | Memory and throughput |
| Consumer concurrency | More consumer instances/threads | Limited by partitions; more downstream load |

Consumer scaling is bounded by assigned partitions for a consumer group. Increasing concurrency beyond useful partition parallelism may add idle consumers rather than throughput.

## 4. Broker and infrastructure considerations

Performance depends on the entire platform:

- **Disk:** sequential log writes, page cache, storage latency, throughput, and capacity.
- **Network:** broker-to-broker replication, producer ingress, consumer egress, and cross-zone traffic.
- **CPU:** compression/decompression, TLS, request handling, and background tasks.
- **Memory:** page cache and JVM/process memory; avoid treating heap as the only useful memory.
- **Partitions:** too few constrain parallelism; too many increase metadata, file handles, recovery, and operational overhead.
- **Replication:** improves durability but adds network and disk work.
- **Placement:** leaders and replicas should be distributed across brokers and failure domains.

Do not change JVM, OS, or broker defaults based on generic internet tuning recipes without measuring the actual bottleneck and validating the deployed Kafka version.

## 5. Capacity planning workflow

1. Estimate average and peak events/second.
2. Measure average and maximum event size.
3. Calculate raw ingress bytes/second.
4. Include replication traffic, consumer egress, protocol overhead, and cross-zone traffic.
5. Define retention and calculate storage.
6. Estimate partition count from throughput, ordering boundaries, and consumer parallelism.
7. Define broker count and failure-domain placement.
8. Load test normal and peak traffic.
9. Test broker loss, consumer restart, and downstream slowdown.
10. Keep capacity headroom for recovery and growth.

### Storage estimate

A first-order estimate:

```text
Raw retained bytes
  = average events/sec
    × average event bytes
    × retention seconds
```

Then account for replication factor, compression, indexes/segment overhead, and operational headroom. Use measured compression ratios rather than assuming a fixed ratio.

## 6. Banking example

Assume a payment platform expects:
- Average: 8,000 events/sec
- Peak: 25,000 events/sec
- Average serialized event size: 2 KB
- Retention: 7 days
- Replication factor: 3

Approximate raw ingress at peak:

```text
25,000 × 2 KB = 50,000 KB/sec ≈ 50 MB/sec
```

This is only a rough payload estimate. It excludes protocol overhead, compression, replication traffic, consumer traffic, and storage effects. Use measured values and consistent decimal/binary units in an actual capacity model.

## 7. Benchmarking strategy

A useful performance test should record:

- Producer throughput and p50/p95/p99 acknowledgement latency
- Consumer throughput and end-to-end processing latency
- Consumer lag by partition
- Broker CPU, memory, disk throughput/latency, and network
- Request queue time and request handler utilization
- Replication lag, ISR changes, and under-replicated partitions
- Error, retry, timeout, and rebalance rates

Test multiple event sizes, key distributions (including skew), compression choices, and replication settings. Include failure tests; a high-throughput test that ignores broker failure is incomplete for a banking workload.

## 8. Troubleshooting performance symptoms

| Symptom | Possible areas to inspect |
|---|---|
| Producer latency increases | Broker request queue, disk, network, ISR, batching, retries |
| Producer buffer exhaustion | Broker unavailable/slow, insufficient buffer, blocked metadata, send rate |
| Consumer lag rises on all partitions | Consumer processing capacity, downstream dependency, broker fetch throughput |
| Lag rises on one partition | Hot key, skew, slow task, partition-specific broker issue |
| Broker CPU high | Compression, TLS, request rate, too many small batches |
| Disk latency high | Storage throughput/IOPS, retention cleanup, replica traffic |
| Replication lag increases | Network, follower disk/CPU, broker overload |
| Frequent rebalances | Slow poll processing, unstable instances, deployment churn, timeout mismatch |

Use metrics to identify the bottleneck before changing configuration.

## 9. Practical tuning order

1. Establish a baseline with production-like workload.
2. Check key distribution and partition-level skew.
3. Check consumer processing and downstream bottlenecks.
4. Tune producer batching and compression.
5. Tune consumer fetch and processing batch sizes.
6. Validate broker disk/network/CPU and replication health.
7. Revisit partition count only with ordering and operational impact understood.
8. Repeat failure tests and verify SLOs.

## 10. Common interview questions

1. What is the difference between throughput and latency?
2. How do `batch.size` and `linger.ms` influence producer performance?
3. How does compression affect CPU and network?
4. Why can't adding consumers always solve lag?
5. How do you estimate Kafka storage for seven days of retention?
6. What are common causes of a hot partition?
7. How does replication factor affect resource consumption?
8. Which metrics would you inspect when producer latency rises?
9. How would you performance-test a payment event pipeline?
10. Why should tuning be measurement-driven?

## 11. Hands-on exercises

- Calculate peak payload ingress from event rate and average event size.
- Estimate seven-day raw storage and then account for replication factor 3.
- Compare producer batch and linger settings using a benchmark.
- Compare compression codecs using representative payment events.
- Simulate consumer slowdown and observe lag.
- Identify a hot partition from per-partition throughput.
- Build a performance test report with p50/p95/p99, throughput, lag, and broker utilization.

## Solution Architect checklist

- Define throughput, latency, availability, and retention requirements.
- Use representative event size and key-distribution assumptions.
- Include replication and consumer traffic in network estimates.
- Include replication factor and measured compression in storage estimates.
- Size partitions for ordering boundaries and consumer parallelism.
- Reserve headroom for broker failure and replica recovery.
- Establish dashboards and alerts before launch.
- Benchmark normal, peak, burst, and failure workloads.
- Record tuning changes and measured before/after results.

## Further reading

- [Producer configuration reference](https://kafka.apache.org/documentation/#producerconfigs)
- [Consumer configuration reference](https://kafka.apache.org/documentation/#consumerconfigs)
- [Broker configuration reference](https://kafka.apache.org/documentation/#brokerconfigs)

## Next section

**09 — Security: SSL, SASL and ACLs**
