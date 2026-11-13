# Exercises — Kafka monitoring, observability and troubleshooting

## Exercise 1: Consumer lag
A partition has log end offset 120,000 and committed offset 118,500.
1. Calculate approximate lag.
2. Explain why this count alone does not tell you the delay.
3. List the additional metrics you would inspect.

## Exercise 2: Dashboard design
Design a Grafana dashboard for a banking payment event pipeline. Include:
- Broker and replication health.
- Producer throughput/errors.
- Consumer lag and event age.
- Fraud decision p99 latency.
- DLT/retry and reconciliation backlog.

Explain which metrics should not contain customer identifiers.

## Exercise 3: Incident investigation
Fraud decision latency has increased from seconds to several minutes.
Write a step-by-step investigation covering ingress rate, lag by partition, key skew, consumer processing time, rebalances, JVM behavior and downstream dependencies.

## Exercise 4: Replication incident
Under-replicated partitions and ISR shrink events increase after a broker restart.
Explain how you would inspect broker logs, disk, network, follower lag and replication traffic. State why reducing durability settings is not the first response.

## Exercise 5: Consumer group instability
A deployment causes frequent rebalances and rising lag.
Identify the metrics and logs you would inspect. Explain the role of max.poll.interval.ms, heartbeats, processing time and deployment churn.

## Exercise 6: SLI/SLO
Define an SLI and an example SLO for payment event freshness. Explain the measurement window, percentile or success ratio, exclusions and alert policy.

## Exercise 7: Runbook
Write a concise on-call runbook for:
- Offline partition.
- Producer error spike.
- Consumer lag growth.
- Connect sink failure.
- Streams state restoration delay.

Use synthetic data only; do not expose customer or payment identifiers in dashboards.
