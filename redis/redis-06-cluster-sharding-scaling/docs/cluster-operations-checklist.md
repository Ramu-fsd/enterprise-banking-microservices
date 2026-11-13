# Redis Cluster Operations Checklist

## Before deployment
- [ ] Define node count, replica count, and failure-domain placement.
- [ ] Validate memory/CPU/network capacity per node.
- [ ] Confirm cluster bus connectivity and firewall rules.
- [ ] Use cluster-aware client libraries and test topology refresh.
- [ ] Review key naming, hash tags, and multi-key command requirements.
- [ ] Define TLS, ACL/authentication, secrets, and network boundaries.

## During scaling / resharding
- [ ] Capture baseline latency, CPU, memory, and replication lag.
- [ ] Review slot ownership and hot slots.
- [ ] Use supported tooling or managed-service workflow.
- [ ] Monitor `MOVED`, `ASK`, `CROSSSLOT`, timeouts, and retries.
- [ ] Avoid unbounded retries; use bounded retry/backoff.
- [ ] Verify slot coverage and application behavior after movement.

## Failure readiness
- [ ] Test primary failure and replica promotion.
- [ ] Confirm client reconnect and slot-map refresh.
- [ ] Document potential recent-write loss due to async replication.
- [ ] Alert on failed slots, node state, replication lag, and hot shards.
- [ ] Keep backup/restore procedures separate from cluster failover.
