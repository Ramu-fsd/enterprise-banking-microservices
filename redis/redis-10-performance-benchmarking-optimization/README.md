# 10 — Redis Performance, Benchmarking and Optimization

A practical performance-engineering module for Redis, covering benchmarking, pipelining, connection management, latency analysis, hot keys, and capacity tuning.

## Learning objectives

- Establish a repeatable Redis performance baseline.
- Understand throughput, latency percentiles, and saturation.
- Use pipelining to reduce network round trips.
- Tune connection pools and client timeouts.
- Identify hot keys, slow commands, and oversized payloads.
- Optimize with evidence rather than guesswork.

## 1. Performance dimensions

Measure the complete request path, not only Redis server command execution.

| Dimension | What to measure |
|---|---|
| Throughput | Operations/second and application requests/second |
| Latency | p50, p95, p99 and max |
| CPU | Redis process and host/container CPU |
| Memory | Used memory, RSS, fragmentation, maxmemory |
| Network | Bytes/sec, packet rate, round-trip time |
| Connections | Active, idle, rejected and blocked clients |
| Cache behavior | Hits, misses, evictions and application hit ratio |
| Application | End-to-end endpoint latency and database fallback rate |

Averages can hide tail-latency problems. Always examine percentiles under realistic concurrency and payload sizes.

## 2. Establish a baseline with redis-benchmark

`redis-benchmark` is useful for a quick server-side baseline. It does not reproduce the full application workload.

Examples:

```bash
redis-benchmark -h 127.0.0.1 -p 6379 -n 100000 -c 50 -t get,set
redis-benchmark -h 127.0.0.1 -p 6379 -n 100000 -c 50 -d 1024
```

Important options include:
- `-n`: total requests.
- `-c`: parallel clients.
- `-d`: data size.
- `-t`: selected test commands.
- `-r`: random key range.
- `-P`: pipeline requests per connection.

Run multiple trials and record environment details. Avoid benchmarking shared or production infrastructure without explicit approval.

## 3. Pipelining

Pipelining sends multiple commands without waiting for each individual response. It reduces round trips and can improve throughput for independent operations.

Example:

```redis
SET customer:100 name:Ravi
SET customer:101 name:Anita
GET customer:100
GET customer:101
```

A client pipeline sends these commands together and then reads the responses.

Trade-offs:
- Larger pipelines can improve throughput but increase response buffering and memory use.
- Very large batches can increase tail latency for other clients.
- Pipelining is not a transaction; commands are not made atomic as a group.
- Choose batch size based on payload, latency objective, and load testing.

## 4. Connection pooling and client configuration

For Spring Boot applications using Lettuce or Jedis:
- Reuse the configured client and connection factory; do not create a new connection per request.
- Configure connect and command timeouts.
- Size pools based on measured concurrency and connection behavior, not by copying a large value.
- Monitor active/idle connections and wait time.
- Account for Redis server `maxclients` and file descriptor limits.
- Avoid excessive connections across many application replicas.

Lettuce supports shared connections for many operations; pooling requirements differ by workload and client behavior. Verify the exact Spring Data Redis/client version before tuning.

## 5. Hot keys and uneven traffic

A hot key receives a disproportionate share of traffic and can become a bottleneck even when the cluster has balanced memory.

Detection:
- Compare per-command latency and throughput.
- Inspect application key-level metrics (sampled; avoid high-cardinality labels).
- Review traffic distribution by key prefix or business identifier.
- Use representative load tests to reproduce hot-key patterns.

Mitigation options:
- Local in-process near-cache for safe, short-lived data.
- Replicate read-heavy immutable data at the application layer.
- Partition the data model where semantics permit.
- Use sharded counters or multiple buckets for high-write counters.
- Apply request coalescing and TTL jitter.
- Avoid a global hash tag that forces all keys into one Redis Cluster slot.

Do not split a key blindly: atomicity, ordering, and read aggregation requirements may change.

## 6. Command and payload optimization

- Prefer purpose-built commands over repeated round trips.
- Avoid `KEYS *` in production; use `SCAN` for incremental iteration.
- Avoid unbounded collections and giant values.
- Keep serialized cache payloads compact.
- Use hashes or structured values only when they improve access patterns and operational behavior.
- Inspect slow commands with `SLOWLOG` and latency monitoring.
- Review command complexity and worst-case collection sizes.

## 7. Latency troubleshooting workflow

1. Confirm customer impact using application p95/p99 and error rate.
2. Compare application Redis-call latency with Redis server-side signals.
3. Check CPU, memory, network, connections, and command throughput.
4. Inspect `SLOWLOG`, `LATENCY LATEST`, and relevant `INFO` sections.
5. Check for hot keys, large payloads, blocking commands, and oversized pipelines.
6. Correlate with deployments, traffic spikes, backups, persistence, and failovers.
7. Change one variable at a time and rerun the same workload.
8. Verify the improvement under realistic concurrency and failure conditions.

Useful commands:

```redis
INFO stats
INFO memory
INFO clients
INFO commandstats
SLOWLOG GET 20
LATENCY LATEST
CLIENT LIST
```

## 8. Capacity and load-test design

A useful test plan includes:
- Representative key distribution and payload sizes.
- Read/write mix matching the application.
- Warm-cache and cold-cache scenarios.
- Normal, peak, and burst traffic.
- Expiration and eviction behavior.
- Failover or node interruption.
- Application connection-pool behavior.
- Database fallback load when cache misses increase.

Capture baseline, test parameters, results, and environment. Repeat after changing Redis version, client library, topology, serialization, or workload.

## 9. Banking/fintech examples

| Scenario | Performance concern | Design response |
|---|---|---|
| Customer profile cache | Read-heavy hot customer | Cache locality, request coalescing, safe near-cache |
| API rate limiter | High write rate on shared key | Bucket/shard counters if semantics permit |
| FX quote cache | Bursty reads and synchronized expiry | TTL jitter and refresh-ahead |
| Session lookup | High cardinality and small payload | Efficient key design and TTL |
| Payment idempotency lookup | Correctness more important than raw throughput | Durable authoritative record and bounded cache acceleration |

## 10. Hands-on lab

Run a disposable Redis instance:

```bash
docker run --name redis-performance-lab -p 6379:6379 -d redis:7
```

Run a quick baseline from a terminal that has `redis-benchmark` installed:

```bash
redis-benchmark -h 127.0.0.1 -p 6379 -n 50000 -c 25 -t get,set
```

Run the command examples in `examples/performance-diagnostics.redis`.

Cleanup:

```bash
docker rm -f redis-performance-lab
```

## 11. Interview questions

1. What is the difference between throughput and latency?
2. Why should p99 latency be monitored?
3. What problem does Redis pipelining solve?
4. Is pipelining equivalent to MULTI/EXEC?
5. How would you size a Redis connection pool?
6. What is a hot key, and how would you detect it?
7. How can a large pipeline hurt latency?
8. How do you investigate a Redis latency spike?
9. How would you benchmark a cache workload realistically?
10. How do you protect a database when Redis becomes unavailable?

## 12. Architecture exercise

Design a performance test and tuning plan for a customer-profile cache:
- Define target throughput and p95/p99 latency.
- Model key distribution and payload size.
- Choose a read/write mix and concurrency levels.
- Compare single commands with pipelining.
- Test connection behavior at expected application replica counts.
- Simulate hot keys, cold cache, expiry bursts, and Redis interruption.
- Document bottlenecks, tuning changes, and measured results.
