# Independent deployability

A service is independently deployable when a compatible release can be built, tested, deployed, monitored and rolled back without requiring a coordinated release of unrelated services.

Consider:
- Backward-compatible API and event changes.
- Expand-and-contract database migrations.
- Consumer-first or producer-first rollout sequencing where required.
- Automated contract and integration tests.
- Centralized configuration and secret management.
- Health checks, readiness, metrics, traces and runbooks.
- Rollback and forward-fix strategies.

Separate deployment units do not guarantee independent deployability if they share release locks, databases or tightly coupled contracts.
