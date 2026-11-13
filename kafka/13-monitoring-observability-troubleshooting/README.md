# 13. Kafka Monitoring, Observability and Troubleshooting

## Why this matters

A Kafka platform can appear healthy while payment events are accumulating, replicas are falling behind, or consumers are repeatedly rebalancing. Production monitoring must connect infrastructure health to business outcomes.

For a banking platform, monitor not only broker CPU and disk but also payment-event freshness, consumer lag, processing failures, replication health and end-to-end time from event creation to downstream completion.

## Learning objectives

- Understand broker, topic, partition, producer and consumer metrics.
- Interpret consumer lag and distinguish it from end-to-end business delay.
- Monitor replication health, ISR changes and under-replicated partitions.
- Use JMX metrics with Prometheus and Grafana.
- Build actionable alerts and dashboards.
- Troubleshoot producer, consumer, broker and Connect/Streams symptoms.
- Define operational SLIs and SLOs for event-driven systems.

## 1. Observability layers

A production Kafka observability design should cover:

1. **Infrastructure:** CPU, memory, disk capacity/latency, network throughput and packet errors.
2. **Broker:** request rates, request latency, network processor idle, request handler idle, partitions, controller activity and log flush behavior.
3. **Replication:** under-replicated partitions, under-minimum-ISR partitions, ISR shrink/expand, follower fetch lag and offline partitions.
4. **Producer:** record send rate, errors, retries, request latency, batch size, compression ratio and buffer exhaustion/wait time.
5. **Consumer:** records consumed, fetch rate, commit rate, rebalance count, poll interval violations, processing latency and lag.
6. **Connect/Streams:** connector/task status, source/sink lag, stream processing latency, state restoration and task failures.
7. **Business:** payment event age, accepted/rejected counts, duplicate detection, fraud decision latency and reconciliation backlog.

See [observability-layers.mmd](diagrams/observability-layers.mmd).

## 2. Consumer lag

Consumer lag is the difference between the latest available offset and the consumer group's committed/current position for a partition. Tooling may display lag with slightly different offset conventions.

Example:
- Partition log end offset: 120,000
- Consumer group's committed offset: 118,500
- Approximate lag: 1,500 records

Lag is a count, not a duration. A lag of 1,500 records may be harmless at high processing rates but serious if the oldest unprocessed payment is already several minutes old.

Monitor:
- Lag per partition and per consumer group.
- Maximum lag, not only group average.
- Lag growth rate and time-to-clear.
- Age of oldest unprocessed event where available.
- Consumer processing rate compared with incoming rate.

A consumer group can show low lag while a business workflow is delayed downstream. Correlate Kafka metrics with trace IDs and business timestamps.

## 3. Important metrics to know

Metric names and availability vary by Kafka version, exporter and monitoring stack. Treat the following as metric concepts and verify exact JMX MBean names for your deployed release.

| Area | Metric / signal | Why it matters |
|---|---|---|
| Broker | Request handler idle / network processor idle | Detects broker saturation |
| Broker | Bytes in/out, messages in | Traffic and capacity trends |
| Broker | Active controller / controller changes | Controller stability |
| Replication | UnderReplicatedPartitions | Partitions below configured replication factor |
| Replication | UnderMinIsrPartitionCount | Writes may be unavailable under min ISR policy |
| Replication | IsrShrinksPerSec / IsrExpandsPerSec | Replica instability |
| Producer | Record send rate / error rate / retries | Publish reliability and throughput |
| Producer | Request latency / buffer available / buffer wait | Backpressure and saturation |
| Consumer | Records consumed rate / fetch latency | Consumption health |
| Consumer | Commit rate / rebalance rate | Group stability |
| Consumer | Lag per partition | Backlog and freshness |
| Connect | Connector/task state, source/sink record rates | Integration health |
| Streams | Process latency, task state, restoration time | Stream application health |

## 4. Prometheus, JMX Exporter and Grafana

A common pattern is:

1. Kafka broker exposes JMX metrics.
2. A JMX Prometheus Exporter exposes selected metrics over HTTP.
3. Prometheus scrapes the exporter endpoint.
4. Grafana visualizes time series and alert rules.
5. Alertmanager or an equivalent notification service routes actionable alerts.

See [prometheus-grafana-flow.mmd](diagrams/prometheus-grafana-flow.mmd).

Security controls:
- Do not expose JMX or exporter endpoints publicly.
- Restrict network access and use authenticated/authorized monitoring paths where supported.
- Avoid high-cardinality labels such as payment IDs, account IDs or raw customer identifiers.
- Scrape at a cadence that provides useful visibility without overloading brokers.
- Version-control dashboards and alert rules.

## 5. Dashboard design

Build separate but correlated dashboard views.

### Kafka platform overview
- Broker availability and cluster size.
- Under-replicated and offline partitions.
- Under-minimum-ISR partitions.
- Broker disk usage and disk latency.
- Network and request handler saturation.
- Produce/fetch throughput and request latency.

### Consumer group health
- Lag by group/topic/partition.
- Lag growth rate.
- Records consumed per second.
- Processing latency and error count.
- Rebalance frequency.
- Oldest event age, if instrumented.

### Banking business view
- Payment events produced and processed per minute.
- End-to-end event age (p50/p95/p99).
- Fraud decision latency.
- Failed/duplicate event counts.
- Outbox backlog and retry/DLT volume.
- Reconciliation backlog and oldest pending payment.

Avoid putting customer identifiers into dashboard labels. Use sampled traces or secured logs for individual investigations.

## 6. Alert design

Alerts should identify symptoms that require action, not simply every metric movement.

Examples:
- Any offline partition: urgent investigation.
- Under-replicated partitions persist beyond a short evaluation window: investigate broker or network health.
- Under-minimum-ISR partitions: producer durability/availability risk.
- Consumer lag grows continuously and oldest event age breaches the service objective: consumer capacity or downstream bottleneck.
- Producer error rate or buffer wait rises sharply: investigate broker availability, quotas, network and downstream pressure.
- Frequent rebalances: inspect member churn, heartbeat/session settings, poll duration and application pauses.
- Disk usage approaches the operational threshold: capacity and retention risk.

Set thresholds from baseline, workload and SLOs. Do not blindly copy universal numeric thresholds.

## 7. Troubleshooting playbooks

### A. Consumer lag is increasing
1. Identify affected group, topic and partitions.
2. Check whether input throughput increased.
3. Compare per-partition lag; a single hot partition points to key skew or uneven work.
4. Check consumer processing latency, errors, CPU, GC and downstream dependencies.
5. Check rebalances, max poll interval violations and partition assignment.
6. Scale consumers only if there are enough partitions and downstream capacity.
7. Fix slow processing or key skew; adding consumers cannot exceed partition parallelism.

### B. Under-replicated partitions
1. Identify affected brokers and partitions.
2. Check broker availability, disk latency, network and GC.
3. Inspect follower fetch lag and ISR shrink/expand.
4. Check broker restarts, throttling and replication traffic.
5. Restore replica health before relaxing durability settings.

### C. Producer errors and retries
1. Separate retriable from non-retriable errors.
2. Check broker availability, metadata refresh, network and ACL/TLS failures.
3. Inspect request latency, buffer availability and buffer wait.
4. Verify acks, min ISR and idempotence settings.
5. Check quotas and payload size.
6. Do not increase retries/timeouts blindly; understand end-to-end delivery and duplicate behavior.

### D. Frequent consumer rebalances
1. Check deployment churn and autoscaling events.
2. Inspect heartbeat/session timeout and max poll interval.
3. Check processing time between polls and long GC pauses.
4. Inspect subscription/assignment strategy and partition count.
5. Verify downstream calls do not block polling indefinitely.
6. Tune only after measuring the cause.

### E. Disk usage rising
1. Check topic retention policies and actual segment growth.
2. Check ingress rate, replication factor and broker distribution.
3. Verify cleanup policy (`delete` vs `compact`) and compaction behavior.
4. Check whether consumers or downstream systems need longer retention.
5. Add capacity or adjust retention only after confirming replay and regulatory requirements.

## 8. SLIs and SLOs for event-driven banking services

Examples of useful SLIs:
- Percentage of payment events successfully published.
- Percentage of events processed within the agreed freshness target.
- p99 event-to-decision latency.
- Percentage of partitions meeting replication policy.
- Consumer backlog age.
- Percentage of connector tasks healthy.

Define SLOs with product and operations owners. An SLO should describe a user/business outcome, not only broker uptime. For example, a payment-risk decision freshness SLO is more meaningful than “Kafka CPU below 70%.”

Use an error budget to guide release risk and reliability work. Document exclusions, measurement windows and alerting policy.

## 9. Production incident scenario

**Scenario:** Payment authorization events are arriving normally, but fraud decisions are delayed.

A strong investigation:
1. Confirm business symptom: event creation time to fraud decision time has increased.
2. Inspect consumer group lag by partition and oldest event age.
3. Compare producer ingress rate with consumer processing rate.
4. Check partition skew and key distribution.
5. Inspect consumer errors, processing latency, CPU/GC and downstream risk service/database latency.
6. Check rebalance frequency and poll interval violations.
7. Mitigate safely: restore dependency, reduce expensive work, scale within partition limits or add capacity after verifying downstream headroom.
8. Validate backlog drain rate and reconcile affected payments.
9. Capture timeline, root cause, contributing factors and preventive actions.

## 10. Interview questions

1. What is consumer lag and why is it not the same as latency?
2. What are under-replicated and under-minimum-ISR partitions?
3. How do you monitor Kafka with JMX, Prometheus and Grafana?
4. What metrics indicate broker saturation?
5. How do you troubleshoot increasing consumer lag?
6. Why can adding consumers fail to reduce lag?
7. What causes frequent consumer group rebalances?
8. How do you investigate producer buffer exhaustion?
9. How would you design Kafka SLOs for a payment platform?
10. What metrics would you put on a banking Kafka dashboard?
11. How do you avoid high-cardinality metrics?
12. How would you lead a production incident involving delayed fraud decisions?

## Architect's checklist

- [ ] Monitor infrastructure, brokers, replication, producers, consumers and business outcomes.
- [ ] Alert on offline and under-minimum-ISR partitions.
- [ ] Track lag per partition and oldest event age.
- [ ] Correlate metrics with traces and business event IDs in secured systems.
- [ ] Keep metric labels low-cardinality and non-sensitive.
- [ ] Define service-level indicators and objectives with owners.
- [ ] Maintain tested incident playbooks and capacity plans.
- [ ] Review dashboards and alerts after incidents.

## Exercises

Complete [exercises/README.md](exercises/README.md).
