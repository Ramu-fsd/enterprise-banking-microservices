# Distributed Caching and Consistency - Architecture Review Checklist

## Data classification and pattern choice
- [ ] Every cached data set has an owner and authoritative source.
- [ ] Acceptable staleness and freshness SLO are documented.
- [ ] Cache-aside/read-through/write-through/write-behind choice is justified.
- [ ] Critical financial decisions do not rely on cached balance or ledger state.
- [ ] Cache is an optimization rather than an accidental source of truth.

## Keys, TTL, and capacity
- [ ] Cache keys are namespaced and include tenant/security scope where required.
- [ ] TTL and jitter are configured.
- [ ] Eviction policy matches workload and failure semantics.
- [ ] Memory, key growth, hot keys, and rejected writes are monitored.
- [ ] Serialization is explicit and safe.

## Invalidation and consistency
- [ ] Cache invalidation occurs after successful authoritative updates.
- [ ] Cross-service invalidation uses a reliable mechanism where needed.
- [ ] Race conditions between readers and writers are considered.
- [ ] Read-your-writes and bounded-staleness behavior are documented.
- [ ] Projection/cache lag is observable.

## Stampede and failure protection
- [ ] Stampede, penetration, and avalanche scenarios are addressed.
- [ ] Cache warming/refresh-ahead is controlled.
- [ ] Cache outage fallback protects the database.
- [ ] Database fallback concurrency and load shedding are bounded.
- [ ] Redis failover and client reconnect behavior are tested.

## Distributed coordination
- [ ] Distributed locks are used only where justified.
- [ ] Lock acquisition uses unique ownership tokens and expiry.
- [ ] Lock release verifies ownership atomically.
- [ ] Fencing or authoritative version checks protect against stale holders.
- [ ] Critical invariants remain enforced by the authoritative data owner.

## Security and operations
- [ ] Redis network access and ACLs are least-privilege.
- [ ] Sensitive values and secrets are not cached unnecessarily.
- [ ] Encryption and retention requirements are addressed.
- [ ] Hit/miss, latency, memory, eviction, and invalidation metrics are monitored.
- [ ] Cache freshness and database fallback SLOs are defined.
- [ ] Runbooks cover outage, failover, warming, and stale data.
