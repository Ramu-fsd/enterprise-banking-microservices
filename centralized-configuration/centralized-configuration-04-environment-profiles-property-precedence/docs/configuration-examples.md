# Banking Configuration Examples

## Account Service
- Dev pool: smaller connection pool for shared non-production infrastructure.
- Prod pool: larger pool, but validate total database connections against maximum pod replicas.
- Cache TTL may be lower in production if freshness requirements demand it.

## Payment Service
- Payment submission retry remains disabled in all sample environments.
- Safe read attempts may differ by environment.
- Production timeouts should be based on partner/network SLAs and end-to-end latency budgets.
- Idempotency retention is a domain decision and must align with payment lifecycle and duplicate protection.

## Customer Service
- Keep response masking enabled by default.
- Limit search page size and request duration.
- Never use profiles to bypass PII authorization or masking controls.

## What belongs elsewhere?
- Passwords and client secrets: Vault.
- Pod replicas, CPU/memory, probes: OpenShift manifests.
- Ledger rules and fee tables: domain-owned data/configuration with proper governance.
- Dynamic rollout percentages: feature management platform where available.
