# Redis Performance Tuning Checklist

## Workload
- [ ] Workload and payload distribution are representative.
- [ ] Read/write mix and concurrency are known.
- [ ] p50, p95, p99 and error rate are captured.
- [ ] Hot-key distribution is understood.

## Client
- [ ] Connections are reused.
- [ ] Connect and command timeouts are explicit.
- [ ] Pool sizing is based on measurements.
- [ ] Retry behavior is bounded with backoff.
- [ ] Pipeline batch size is load-tested.

## Redis
- [ ] CPU, memory, RSS and network are monitored.
- [ ] Slow commands and command complexity are reviewed.
- [ ] Large keys and unbounded collections are controlled.
- [ ] Evictions and cache hit ratio are tracked.
- [ ] Persistence and replication overhead are considered.
- [ ] Cluster slot and hot-shard distribution are reviewed.

## Application
- [ ] Cache stampede protection is evaluated.
- [ ] Database fallback is protected from overload.
- [ ] Cache outage behavior is explicit.
- [ ] High-cardinality metrics are avoided.
- [ ] End-to-end endpoint latency is measured.

## Change management
- [ ] One tuning variable is changed at a time.
- [ ] Same benchmark is rerun before and after.
- [ ] Results and environment are documented.
- [ ] Production rollout and rollback are planned.
