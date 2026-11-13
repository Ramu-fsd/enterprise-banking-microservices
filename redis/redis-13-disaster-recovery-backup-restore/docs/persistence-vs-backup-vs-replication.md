# Persistence vs Backup vs Replication

| Mechanism | Main purpose | What it protects against | Important limitation |
|---|---|---|---|
| RDB snapshot | Point-in-time dataset snapshot | Process/host loss when snapshot is stored safely | Changes since the snapshot may be lost |
| AOF | Record write operations for local recovery | Redis process restart and some crash scenarios | Not a substitute for an independently retained backup |
| Replication | Keep replicas current with a primary | Some node failures and read scaling | Accidental deletion/corruption can replicate |
| Sentinel | Monitor/promote Redis primary | Primary node failure | Does not provide historical recovery |
| Redis Cluster | Shard data and provide node-level failover | Shard/node failures within topology | Not a backup or regional DR strategy |
| Off-host backup | Recover historical data after larger failures | Host, cluster, operator and selected corruption scenarios | Requires tested restore procedure |

## Banking workload classification

- Customer profile cache: often rebuildable from the authoritative database; recovery may prioritize service availability over restoring old cache contents.
- Session data: determine whether sessions can be reissued or must survive a regional outage.
- Rate-limit counters: define whether a reset creates unacceptable abuse risk; consider a conservative fallback.
- Idempotency records: if held in Redis, assess whether loss could permit duplicate business operations. Prefer durable database enforcement for financial operations.
- Streams/queues: define message durability, consumer recovery and replay requirements explicitly.
- Financial balances and ledger: keep authoritative records in the transactional database, not Redis.

## Design rule

Replication improves availability. Backups provide recoverability to an earlier state. A robust plan may require both, plus an authoritative source from which caches can be rebuilt.
