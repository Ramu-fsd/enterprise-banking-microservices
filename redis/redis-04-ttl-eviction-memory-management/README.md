# 04 — TTL, Eviction and Memory Management

A practical Redis operations module for Java/backend engineers and solution architects, using banking and fintech examples.

## Learning objectives

By the end of this section, you should be able to:
- Explain Redis key expiration and the difference between TTL and eviction.
- Choose an eviction policy based on the workload and data criticality.
- Estimate memory needs and identify sources of memory overhead.
- Investigate large keys, fragmentation, and memory pressure safely.
- Define operational dashboards, alerts, and runbooks for Redis.

## 1. Expiration is not eviction

**Expiration** is the lifecycle rule attached to an individual key. A key becomes eligible for deletion when its deadline passes.

**Eviction** is Redis removing keys to satisfy the configured memory limit when memory is constrained and the selected policy permits it.

A key with a TTL is not guaranteed to disappear at the exact millisecond its deadline passes. Redis uses passive expiration when an expired key is accessed and active expiration cycles to find expired keys.

Useful commands:

```redis
SET session:abc "user-123" EX 1800
EXPIRE customer:123 300
PEXPIRE quote:123 1500
TTL customer:123
PTTL quote:123
EXPIREAT report:daily 1790000000
PERSIST customer:123
```

`TTL` returns:
- `-2`: key does not exist.
- `-1`: key exists but has no expiration.
- Non-negative integer: remaining lifetime in seconds.

`PTTL` reports milliseconds. `PERSIST` removes the expiration. `EXPIREAT` accepts a Unix timestamp in seconds.

## 2. Expiration behavior and design implications

- Expiration is a key-level policy; Redis does not infer business validity.
- Expiration deadlines are based on absolute time internally. Clock correctness matters when using timestamp-based expiration.
- Updating a key with commands that replace its value can affect its TTL; verify command semantics rather than assuming the TTL is preserved.
- Keyspace notifications can publish expiration events, but they are not a durable event log and should not be the only mechanism for critical business workflows.
- Do not use TTL as the sole control for financial correctness, settlement, or ledger retention.

### Banking examples

| Data | Typical lifecycle approach | Important caution |
|---|---|---|
| Login/session cache | TTL | Revalidate authorization and revoke when required |
| Customer profile cache | TTL + explicit invalidation | Database remains authoritative |
| FX indicative quote | Short TTL | Never treat an expired quote as executable |
| Idempotency response cache | TTL aligned to retry contract | Durable duplicate protection may need a database record |
| Payment/ledger record | Durable database retention | Do not rely on Redis TTL |

## 3. Eviction policies

Configure a memory limit and choose a policy deliberately. Common policies include:

| Policy | Candidate keys | Typical fit |
|---|---|---|
| `noeviction` | No keys are evicted | Fail writes at limit; useful when silent data loss is unacceptable |
| `allkeys-lru` | Any key | General-purpose cache |
| `volatile-lru` | Keys with TTL | Cache where only expiring keys may be removed |
| `allkeys-lfu` | Any key | Workloads with frequently reused hot keys |
| `volatile-lfu` | Keys with TTL | TTL-managed cache with frequency skew |
| `allkeys-random` | Any key, randomly | Workloads where recency/frequency is not useful |
| `volatile-random` | Keys with TTL, randomly | TTL-only candidate set |
| `volatile-ttl` | Keys with TTL; shorter TTL first | Preferentially remove keys closer to expiry |

LRU means least recently used; LFU means least frequently used. Redis uses approximations rather than maintaining a perfect global ordering. LFU policies use frequency-oriented counters and decay behavior.

**Important:** `volatile-*` policies can behave like `noeviction` if no keys have an expiration set. `noeviction` does not mean Redis has unlimited memory; writes that require additional memory can fail.

Inspect and configure:

```redis
CONFIG GET maxmemory
CONFIG GET maxmemory-policy
INFO memory
```

Example configuration (choose values after capacity testing):

```conf
maxmemory 4gb
maxmemory-policy allkeys-lru
```

Do not blindly copy `4gb`; leave headroom for process overhead, replication buffers, persistence activity, clients, and the host/container.

## 4. Memory management

Useful commands:

```redis
INFO memory
MEMORY STATS
MEMORY DOCTOR
MEMORY USAGE customer:123
DBSIZE
```

Investigate:
- `used_memory`: memory allocated by Redis.
- `used_memory_rss`: resident memory reported by the operating system.
- `mem_fragmentation_ratio`: a useful signal, not a diagnosis by itself.
- Dataset growth and key count.
- Large hashes, lists, sets, sorted sets, and streams.
- Replication and client output buffers.
- Persistence fork/copy-on-write memory effects.

A high RSS-to-used-memory ratio can indicate allocator fragmentation or other process-level overhead. Check trends and workload context before taking action.

### Large-key investigation

1. Use `SCAN` to iterate keys; avoid `KEYS *` on production instances.
2. Sample keys by prefix and inspect types with `TYPE`.
3. Use `MEMORY USAGE key` on representative candidates.
4. Inspect collection cardinality (`HLEN`, `LLEN`, `SCARD`, `ZCARD`, `XLEN`).
5. Check whether a single key is growing without bounds.
6. Plan remediation with application owners; deleting or restructuring a live key can affect production traffic.

`UNLINK` schedules memory reclamation asynchronously for supported objects; `DEL` performs deletion synchronously and may block longer for large objects. Neither should be used casually as a production cleanup strategy.

## 5. Capacity planning example

Assume:
- 2 million cached customer summaries.
- Average serialized payload: 1.5 KB.
- Estimated key/object/allocator overhead: 0.5 KB per entry (illustrative only).

Approximate dataset estimate:

`2,000,000 × (1.5 KB + 0.5 KB) = 4,000,000 KB ≈ 3.8 GiB`

This is a starting estimate, not a production sizing result. Validate with representative data and measure actual `MEMORY USAGE`, RSS, replication, persistence, and peak traffic. Include headroom and failover capacity.

## 6. Production monitoring

Track at minimum:
- Used memory, RSS, fragmentation ratio, and memory limit utilization.
- Evicted keys and expired keys (`INFO stats`).
- Rejected writes / OOM errors.
- Key count and dataset growth rate.
- Cache hit/miss ratio and application latency.
- Connected clients and client buffer growth.
- Replication lag and persistence health where applicable.

Alert on sustained memory pressure, unexpected eviction growth, OOM write failures, sudden key-count changes, and abnormal RSS growth. Thresholds should be set from load-test baselines and service SLOs, not copied blindly.

## 7. Hands-on lab

Start a disposable Redis instance, then run the commands in `examples/ttl-eviction-memory.redis` one block at a time.

Suggested local Docker command:

```bash
docker run --name redis-memory-lab -p 6379:6379 -d redis:7
docker exec -it redis-memory-lab redis-cli
```

Cleanup:

```bash
docker rm -f redis-memory-lab
```

Do not run destructive experiments against a shared or production Redis instance.

## 8. Interview questions

1. What is the difference between TTL expiration and maxmemory eviction?
2. Why can an expired key still occupy memory briefly?
3. Compare `allkeys-lru`, `allkeys-lfu`, and `volatile-ttl`.
4. What happens when `volatile-lru` is configured but no keys have TTL?
5. Why is `noeviction` often considered for data that must not be silently discarded?
6. How would you investigate a sudden increase in Redis RSS?
7. Why should `KEYS *` be avoided in production?
8. When would you use `UNLINK` instead of `DEL`?
9. How do replication and persistence affect memory headroom?
10. How would you design a Redis memory alert for a payment platform?

## 9. Architecture exercise

Design a Redis tier for a payment platform with:
- Customer profile cache (TTL + explicit invalidation).
- Session cache (TTL).
- Short-lived FX quote cache.
- Rate-limit counters.
- Durable payment and ledger records stored outside Redis.

Document key prefixes, TTLs, eviction policy, memory limit, failure behavior, metrics, and what happens when Redis reaches its limit. Explain which data may be recomputed and which must never be lost.
