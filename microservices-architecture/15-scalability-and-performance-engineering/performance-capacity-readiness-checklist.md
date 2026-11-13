# Performance and Capacity Readiness Checklist

## Workload and objectives
- [ ] Peak, average, burst, and seasonal workload profiles are documented.
- [ ] RPS and business TPS are distinguished.
- [ ] Payload sizes, read/write mix, concurrency, and tenant skew are represented.
- [ ] p50, p95, p99, error-rate, and throughput objectives are agreed.
- [ ] End-to-end latency budgets include dependency and network time.
- [ ] Capacity headroom and failure scenarios are defined.

## Application and JVM
- [ ] CPU, heap, allocation, GC, threads, and queue metrics are available.
- [ ] Profiling identifies hot paths and excessive allocation.
- [ ] Thread pools and concurrency are bounded.
- [ ] Virtual-thread usage is validated against blocking dependencies.
- [ ] Serialization and payload sizes are measured.
- [ ] Timeouts and deadlines are configured consistently.

## Database and cache
- [ ] Query plans, indexes, and slow queries are reviewed.
- [ ] Connection pools are sized across all replicas, not per pod in isolation.
- [ ] Pool wait time and database connection limits are monitored.
- [ ] Transactions are short and lock contention is understood.
- [ ] Cache hit ratio, TTL, hot keys, and invalidation are monitored.
- [ ] Financial source-of-truth data is not made dependent on an unsafe cache.

## Kafka and asynchronous workloads
- [ ] Partition count supports required consumer parallelism.
- [ ] Key distribution is checked for hot partitions.
- [ ] Producer batching, compression, acknowledgments, and in-flight behavior are tested.
- [ ] Consumer lag, processing time, retries, and DLT rates are monitored.
- [ ] Consumer concurrency is bounded by downstream capacity.
- [ ] Rebalance and replay behavior are tested.

## Kubernetes / OpenShift
- [ ] CPU and memory requests/limits are based on measurement.
- [ ] HPA min/max replicas and behavior are validated under load.
- [ ] Custom metrics are available if CPU/memory do not represent demand.
- [ ] Cluster capacity can accommodate HPA scale-out and rollout surge.
- [ ] Pod disruption budgets and topology spread support availability goals.
- [ ] CPU throttling, OOM kills, scheduling failures, and restarts are monitored.

## Overload and resilience
- [ ] Queues and concurrency are bounded.
- [ ] Rate limits, admission control, and load shedding are defined.
- [ ] Retry policies use backoff, jitter, and retry budgets.
- [ ] Idempotency protects retried business operations.
- [ ] Bulkheads isolate critical dependencies.
- [ ] Degradation behavior is documented and tested.

## Testing and operations
- [ ] Load, stress, spike, soak, and failover tests are planned as appropriate.
- [ ] Test data and environment are representative.
- [ ] Production load testing requires explicit approval and safeguards.
- [ ] Performance regression thresholds are part of release readiness.
- [ ] Dashboards correlate application, JVM, database, Kafka, cache, and platform metrics.
- [ ] Runbooks identify safe mitigation options and dependency limits.
- [ ] Capacity assumptions, measured results, and residual risks are documented.
