# Shared database anti-pattern

A shared database becomes an anti-pattern when multiple services directly read and write each other's tables or depend on the same internal schema.

```mermaid
flowchart TB
  P[Payment Service] --> DB[(Shared tables)]
  A[Account Service] --> DB
  L[Ledger Service] --> DB
```

Typical problems:
- Schema changes require coordinated deployments.
- Ownership of business rules becomes unclear.
- One service can bypass another service's validation.
- Teams become coupled through SQL and table structures.
- Scaling and security boundaries become harder to reason about.

A shared database server is not automatically wrong. The key issue is shared ownership and direct cross-service access to private tables.
