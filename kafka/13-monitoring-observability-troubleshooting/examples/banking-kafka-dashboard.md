# Banking Kafka dashboard blueprint

## 1. Platform overview
- Broker count and availability
- Offline partitions
- Under-replicated partitions
- Under-minimum-ISR partitions
- Broker disk usage and disk latency
- Produce/fetch request latency
- Network throughput and request handler utilization

## 2. Payment event pipeline
- Payment events produced/sec
- Payment events consumed/sec
- Consumer lag by group and partition
- Oldest unprocessed event age
- Event-to-fraud-decision latency (p50/p95/p99)
- Processing failures and retry/DLT rate

## 3. Consumer health
- Rebalances per group
- Commit rate and commit failures
- Processing duration
- Poll interval violations
- JVM heap, GC pause and CPU
- Downstream database/API latency

## 4. Connect and Streams
- Connector and task state
- Source and sink records/sec
- Connector retry/error rate
- Streams task state
- State restoration duration
- Processing latency and state-store disk usage

## 5. Dashboard design notes
- Use low-cardinality labels.
- Keep account/payment identifiers out of metric dimensions.
- Link to secured logs/traces for individual event investigation.
- Show both technical health and business freshness.
- Add owner, SLO and runbook metadata to each dashboard.
