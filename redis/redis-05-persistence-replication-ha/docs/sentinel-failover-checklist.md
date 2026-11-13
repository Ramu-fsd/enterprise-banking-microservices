# Sentinel Failover Readiness Checklist

## Topology
- [ ] Multiple Sentinel processes are deployed across independent failure domains.
- [ ] Quorum and failover authorization are understood.
- [ ] Primary and replica placement avoids a single host/zone dependency.
- [ ] Network paths and firewall rules are tested.

## Client behavior
- [ ] Application uses Sentinel-aware discovery or a compatible managed-service endpoint.
- [ ] Client refreshes the primary address after failover.
- [ ] Connection pools recover from disconnects.
- [ ] Retry logic is bounded and uses backoff.
- [ ] Writes are idempotent or safely reconciled where required.
- [ ] Read-from-replica behavior is allowed only for stale-tolerant operations.

## Operations
- [ ] Alerts cover primary state, replica count, replication lag, and Sentinel quorum.
- [ ] Failover is tested during a controlled exercise.
- [ ] Runbook identifies the current primary and recovery owner.
- [ ] Backup and restore procedures are separate from failover procedures.
- [ ] RPO/RTO and known data-loss scenarios are documented.
