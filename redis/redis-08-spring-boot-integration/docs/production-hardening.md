# Production Hardening Checklist

- [ ] Replace the demo repository with an authoritative database implementation.
- [ ] Define per-cache TTLs based on freshness and business requirements.
- [ ] Use explicit invalidation or reliable event-driven invalidation for writes from other services.
- [ ] Configure Redis TLS, ACL credentials, and secret-manager rotation.
- [ ] Set connection and command timeouts.
- [ ] Define cache outage behavior per endpoint (fail open or fail closed).
- [ ] Add cache hit/miss, Redis latency, and error metrics.
- [ ] Protect hot keys and consider stampede prevention.
- [ ] Avoid caching sensitive data without approval.
- [ ] Test serialization compatibility across deployments.
- [ ] Validate behavior under Redis failover and cache flush.
- [ ] Keep payment ledger and idempotency authority in durable storage.
