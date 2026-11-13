# Kafka metrics and alert reference

Metric names differ by Kafka version and exporter mapping. Treat these as operational concepts; verify exact MBeans and Prometheus metric names in your environment.

| Signal | Interpretation | Investigation |
|---|---|---|
| Consumer lag rising | Consumers are falling behind | Input rate, processing rate, partition skew, downstream latency |
| Offline partitions | No available leader for partition | Broker health, controller logs, replica state |
| Under-replicated partitions | Replicas are not caught up | Follower broker, disk, network, replication throttles |
| Under-minimum-ISR partitions | ISR below configured write requirement | Broker/replica availability and durability policy |
| ISR shrink rate elevated | Replicas repeatedly leave ISR | Network, disk, GC, broker restarts |
| Producer retries elevated | Requests are being retried | Broker health, network, quotas, timeouts |
| Producer buffer wait elevated | Producer cannot enqueue records promptly | Broker throughput, network, batching, buffer sizing |
| Request handler idle low | Broker request handlers are busy | CPU, request load, expensive requests |
| Rebalance rate elevated | Consumer group membership/assignment unstable | Deployment churn, poll duration, heartbeat and GC |
| Connect task failed | Connector integration stopped or degraded | Connector logs, destination/source availability, config |
| Streams restoration slow | State store recovery delays readiness | Changelog volume, disk, network, local state |

## Alert principles

- Alert on sustained symptoms and user/business impact.
- Page for offline partitions and payment freshness SLO breaches according to the service's severity policy.
- Use warning alerts for trends such as disk growth or lag growth before an SLO is breached.
- Include runbook links, affected cluster/topic/group and owner.
- Avoid labels containing account IDs, payment IDs or customer data.
