# 05 — Persistence, Replication and High Availability

A practical Redis operations module focused on durability, replica topology, failover, and recovery for banking and fintech workloads.

## Learning objectives

- Compare RDB snapshots and AOF logging.
- Understand replication and the primary/replica model.
- Explain Redis Sentinel monitoring and automatic failover.
- Plan backup, restore, recovery objectives, and operational tests.
- Recognize the limits of Redis durability for financial records.

## 1. Persistence overview

Redis is commonly used as a cache, but it can also persist its in-memory dataset. Persistence configuration should follow the data-loss tolerance and recovery requirements of the workload.

### RDB snapshots

RDB creates point-in-time snapshots of the dataset.

Typical configuration examples:

```conf
save 900 1
save 300 10
save 60 10000
dbfilename dump.rdb
dir /data
```

Advantages:
- Compact snapshot files.
- Useful for backups and faster bulk loading in many scenarios.
- Can be scheduled around operational requirements.

Trade-offs:
- Changes since the last successful snapshot may be lost after a failure.
- Snapshot creation can cause memory and I/O pressure; copy-on-write effects matter.
- A snapshot is not a transaction log.

### AOF (Append Only File)

AOF records write operations so Redis can reconstruct the dataset during restart.

Example configuration:

```conf
appendonly yes
appendfilename "appendonly.aof"
appendfsync everysec
```

Common fsync policies:
- `always`: fsync after every write; stronger persistence behavior with higher latency cost.
- `everysec`: fsync approximately once per second; commonly used balance, with a potential recent-write loss window.
- `no`: let the operating system decide when to flush; lower explicit fsync overhead but less predictable durability.

AOF can grow and requires rewrite/compaction. Redis versions differ in AOF file layout and rewrite behavior; consult the documentation for the deployed version.

### RDB vs AOF

| Dimension | RDB | AOF |
|---|---|---|
| Mechanism | Point-in-time snapshot | Write-operation log |
| Recovery | Load snapshot | Replay logged operations |
| Recent-write loss | Since last snapshot | Depends on fsync policy and failure mode |
| File size | Often compact | Can be larger before rewrite |
| Operational concern | Snapshot schedule and fork/COW | Rewrite, fsync, replay time |

Redis can be configured with both. This may provide complementary recovery options, but it does not replace tested backups or an authoritative durable database.

## 2. Replication

Redis replication commonly uses a primary and one or more replicas.

- The primary accepts writes.
- Replicas receive and apply the primary's data stream.
- Replicas can serve reads if the application accepts replication lag and potentially stale data.
- Replication is generally asynchronous; a successful primary write does not automatically mean every replica has applied it.

Example configuration:

```conf
replicaof 10.0.0.10 6379
masterauth <secret-from-secret-manager>
```

Use placeholders only in configuration examples. Do not commit real passwords or tokens.

### Replication concepts

- Initial synchronization: a new or disconnected replica obtains a dataset from the primary.
- Replication backlog: a buffer that can help replicas partially resynchronize after brief disconnections.
- Full resynchronization: a replica may need a fresh dataset transfer if partial resync is not possible.
- Replication lag: time or offset difference between primary and replica.
- Read scaling: replicas may distribute read load, but stale reads must be acceptable.

Useful commands:

```redis
INFO replication
ROLE
WAIT 1 1000
```

`WAIT` asks Redis to wait for acknowledgements from a number of replicas for prior writes on the current connection. It can improve acknowledgement guarantees in some workflows, but it does not make Redis a strongly consistent consensus database or guarantee durable disk persistence on replicas.

## 3. High availability with Sentinel

Redis Sentinel provides monitoring, notifications, and automatic failover for non-clustered Redis primary/replica deployments.

Sentinel responsibilities:
1. Monitor configured Redis instances.
2. Detect that a primary is subjectively down (SDOWN).
3. Reach agreement that it is objectively down (ODOWN), based on quorum and Sentinel coordination.
4. Select and promote a suitable replica.
5. Reconfigure other replicas to follow the new primary.
6. Notify clients through Sentinel-aware discovery.

A production Sentinel deployment normally uses multiple Sentinel processes across independent failure domains. Quorum and failover authorization are related but distinct concepts; design them deliberately.

Example Sentinel configuration:

```conf
sentinel monitor banking-cache 10.0.0.10 6379 2
sentinel down-after-milliseconds banking-cache 5000
sentinel failover-timeout banking-cache 60000
sentinel parallel-syncs banking-cache 1
```

This is illustrative, not a universal production configuration. Test failure detection and client reconnection behavior under realistic network conditions.

Useful commands:

```redis
SENTINEL masters
SENTINEL master banking-cache
SENTINEL replicas banking-cache
SENTINEL get-master-addr-by-name banking-cache
```

Run Sentinel commands against a Sentinel endpoint, not a normal Redis data port.

## 4. Failure scenarios and recovery

| Failure | Expected mechanism | Application concern |
|---|---|---|
| Redis process restart | Persistence loads dataset | Startup/recovery time |
| Primary host failure | Sentinel promotes replica | Writes may pause; recent async writes may be absent |
| Replica failure | Primary continues; replica reconnects | Reduced redundancy |
| Network partition | Sentinel quorum and topology rules | Split-brain risk and client routing |
| Disk full during persistence | Persistence may fail | Alert and restore disk headroom |
| Corrupt/missing backup | Restore fails | Backup verification and off-host copies |

A failover is not necessarily lossless. Because replication is asynchronous, a promoted replica may not contain the latest writes acknowledged by the old primary. Application correctness must tolerate this or use a different authoritative persistence layer.

## 5. Backup and restore discipline

A backup is useful only if it can be restored.

Recommended controls:
- Store backups outside the Redis host and failure domain.
- Encrypt backups in transit and at rest.
- Apply access controls and retention policies.
- Record backup completion, size, checksum, and source instance.
- Perform scheduled restore tests in an isolated environment.
- Measure actual recovery time and data-loss window.
- Document a controlled promotion/recovery procedure.

Never test restore by overwriting a live production data directory.

## 6. Banking/fintech architecture guidance

Use Redis for cache, session, rate limiting, and selected transient coordination data. Keep the authoritative payment ledger, settlement records, and financial transaction history in a durable database designed for those guarantees.

For example:
- Customer profile cache: RDB/AOF may aid recovery, but database remains authoritative.
- Session cache: short TTL; re-authentication is possible after cache loss.
- Rate-limit counters: decide whether reset after failover is acceptable.
- Payment idempotency: if duplicate prevention is business-critical, retain the authoritative idempotency record in a durable store.
- Payment ledger: do not make Redis persistence/replication the sole system of record.

## 7. Hands-on lab

Start a local Redis container with persistence enabled:

```bash
docker run --name redis-persistence-lab -p 6379:6379 -d redis:7 redis-server --appendonly yes
docker exec -it redis-persistence-lab redis-cli
```

Run the commands in `examples/persistence-replication.redis`.

Inspect persistence and replication:

```redis
INFO persistence
INFO replication
CONFIG GET appendonly
CONFIG GET save
```

Cleanup:

```bash
docker rm -f redis-persistence-lab
```

For Sentinel, use the supplied conceptual configuration in `examples/sentinel.conf` as a starting point and create a separate multi-container lab. Do not assume a single Redis process demonstrates automatic failover.

## 8. Interview questions

1. Compare RDB and AOF.
2. What is the effect of `appendfsync everysec`?
3. Why can RDB snapshotting increase memory pressure?
4. How does Redis replication work?
5. What is the difference between partial and full resynchronization?
6. Why can a replica return stale data?
7. Explain SDOWN and ODOWN in Sentinel.
8. What is the purpose of Sentinel quorum?
9. Is Sentinel failover lossless? Why or why not?
10. How would you design and test Redis backup and restore for a fintech platform?

## 9. Architecture exercise

Design a highly available Redis tier for a customer-profile cache:
- One primary and at least two replicas.
- Sentinel processes distributed across failure domains.
- Explicit RDB/AOF policy.
- Off-host backup storage and restore tests.
- Client-side Sentinel discovery and reconnect behavior.
- Metrics for replication lag, failover, persistence, and memory.

Document RPO/RTO targets, what data may be lost, and how applications recover when Redis is unavailable.
