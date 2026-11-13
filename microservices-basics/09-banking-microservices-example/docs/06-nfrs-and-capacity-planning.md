# NFRs and capacity planning

Do not present arbitrary numbers as agreed requirements. First obtain workload, business criticality, peak patterns, geographic needs, regulatory obligations and recovery objectives.

## NFR categories

| Category | Questions / measures |
|---|---|
| Availability | Monthly target, maintenance window, dependency availability |
| Latency | p50/p95/p99 by API and business journey |
| Throughput | Average TPS, peak TPS, burst duration, concurrency |
| Scalability | Horizontal scaling, queue growth, partition strategy |
| Durability | Acknowledgement policy, replication, backup and restore |
| Consistency | Strong consistency boundaries, eventual consistency windows |
| Security | Authentication, authorization, encryption, audit, key rotation |
| Resilience | Timeout, retry, circuit breaker, bulkhead, failover |
| Observability | SLIs, SLOs, traces, logs, metrics, alerting |
| Recovery | RPO, RTO, DR topology and tested runbooks |

## Capacity estimation method

1. Determine average requests per second from daily transaction volume and operating hours.
2. Apply a measured peak-to-average factor based on traffic history.
3. Estimate downstream calls per request and fan-out.
4. Estimate event volume, average event size, retention and replication.
5. Load test with realistic payloads and data distributions.
6. Measure CPU, memory, connection pools, database IOPS, network and consumer lag.
7. Set autoscaling thresholds using saturation and latency, not CPU alone.
8. Validate failure capacity: what happens when one zone or dependency is unavailable?

Example formula:

`Average TPS = daily transactions / seconds in the business processing window`

This is only a starting point; production sizing must account for peakiness, retries, batch jobs and workload mix.
