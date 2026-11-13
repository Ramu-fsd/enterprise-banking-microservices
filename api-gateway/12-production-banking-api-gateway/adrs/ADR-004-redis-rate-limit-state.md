# ADR-004: Use Redis for Shared Quota State

- **Status:** Proposed
- **Decision:** Use Redis only for distributed quota/rate-limit state where shared counters are needed across gateway replicas. Define route-specific outage behavior.
- **Context:** Local in-memory counters are inconsistent across replicas.
- **Consequences:** Shared limits become consistent within Redis semantics, but Redis becomes a dependency for quota evaluation and needs HA/monitoring.
- **Revisit when:** Native gateway/API-management quotas or a different shared-state platform is adopted.
