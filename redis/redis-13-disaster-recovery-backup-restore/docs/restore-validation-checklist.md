# Restore Validation Checklist

## Technical checks
- [ ] Redis starts without persistence/load errors.
- [ ] Redis version and configuration are compatible.
- [ ] Expected DB/keyspace counts are plausible.
- [ ] Representative key types and values are correct.
- [ ] TTLs are present and within expected ranges.
- [ ] No unexpected expired or persistent keys.
- [ ] Replication/cluster state is healthy if applicable.
- [ ] Memory usage fits target capacity.
- [ ] ACLs, TLS and client authentication are enabled.

## Application checks
- [ ] Application connects using the intended endpoint and credentials.
- [ ] Cache miss/rebuild path works.
- [ ] Stale cache cannot override authoritative database state.
- [ ] Session and rate-limit behavior is acceptable.
- [ ] Stream consumer offsets/pending entries are handled as designed.
- [ ] Idempotency and payment correctness remain enforced by durable systems.
- [ ] Smoke tests and synthetic transactions pass.

## Recovery acceptance
- [ ] Business owner confirms service usability.
- [ ] Measured RPO/RTO recorded.
- [ ] Monitoring and alerts are active.
- [ ] Traffic cutover approved.
- [ ] Incident timeline and evidence stored.
