# Redis Memory Investigation Runbook

## Purpose

A safe first-response guide for elevated Redis memory usage, evictions, or OOM write failures.

## 1. Establish impact

- Identify affected application(s), region, Redis primary/replica, and start time.
- Check customer-facing latency, error rate, cache miss rate, and write failures.
- Confirm whether the incident is isolated to one deployment or shared infrastructure.
- Avoid restarting or flushing Redis as an initial diagnostic step.

## 2. Collect a baseline

Run read-only diagnostics:

```redis
INFO memory
INFO stats
INFO keyspace
INFO clients
MEMORY STATS
CONFIG GET maxmemory
CONFIG GET maxmemory-policy
```

Record timestamps and compare with a known-good baseline.

## 3. Look for likely causes

- Normal growth in key count or payload size.
- Missing or unexpectedly long TTLs.
- A hot key or unbounded collection.
- Client output buffers or connection growth.
- Replication backlog/buffers.
- Persistence fork and copy-on-write effects.
- Fragmentation or host/container memory pressure.
- Recent release changing cache payloads or key cardinality.

## 4. Find large keys carefully

Use incremental scans and targeted sampling:

```redis
SCAN 0 MATCH customer:* COUNT 500
TYPE customer:123
MEMORY USAGE customer:123
HLEN customer:123
LLEN queue:123
SCARD tags:123
ZCARD ranking:daily
XLEN payment-events
```

`SCAN` may return duplicates and may require multiple iterations until cursor `0` is returned. Do not assume one call returns all keys. Avoid `KEYS *` in production.

## 5. Mitigation decision

Before changing policy, deleting keys, or reducing TTL:
- Confirm the data is disposable/recomputable.
- Check downstream database capacity and cache-miss amplification risk.
- Estimate impact of mass expiration or eviction.
- Obtain service-owner approval and follow change controls.
- Prefer a controlled application fix or capacity adjustment over indiscriminate deletion.

Potential actions, subject to approval:
- Stop or roll back the release causing unbounded growth.
- Correct missing TTLs for newly written cache entries.
- Reduce payload size or split oversized objects.
- Add capacity with validated headroom.
- Tune policy only after testing and confirming the data contract.

## 6. Recovery validation

- Confirm memory utilization stabilizes.
- Confirm OOM errors and eviction rate return to expected levels.
- Check application latency, cache hit ratio, database load, and error rate.
- Verify replication and persistence health.
- Document root cause, contributing factors, and preventive actions.

## 7. Suggested alert set

| Signal | Alert intent |
|---|---|
| Memory utilization | Sustained high percentage of configured maxmemory |
| Evicted keys | Unexpected increase above workload baseline |
| Rejected writes / OOM | Any sustained or customer-impacting occurrence |
| RSS / fragmentation | Abnormal divergence from historical baseline |
| Key count growth | Unexpected rate of increase |
| Cache hit ratio | Sudden drop with database load increase |
| Replication health | Lag or disconnection beyond service objective |

Set numeric thresholds using load tests, normal traffic, infrastructure limits, and SLOs.
