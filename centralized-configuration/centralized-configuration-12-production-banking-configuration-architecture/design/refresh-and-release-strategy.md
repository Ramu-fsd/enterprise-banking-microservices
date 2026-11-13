# Refresh and Release Strategy

## Change classes

| Change | Recommended approach |
|---|---|
| Low-risk operational value | Validate, approve, deploy to canary, refresh scoped service |
| Payment/fraud threshold | Business + risk approval, staged rollout, explicit verification |
| Security policy | Security approval, compatibility tests, controlled rollout and audit |
| Secret rotation | Vault lease/rotation workflow; not a Git config refresh |
| Emergency rollback | Restore previous approved commit/version and trigger controlled refresh |

## Propagation design
- Use Spring Cloud Bus for coordinated event distribution where the operational need justifies it.
- Prefer targeted refresh if supported by the chosen platform and service design.
- Use idempotent refresh handling and monitor event delivery.
- Define propagation SLO and maximum stale-value window.
- Validate values at application startup and refresh time.

## Rollback
Record the exact configuration commit and release label. Revert to a known-good commit, validate it, and trigger refresh. Confirm the effective value from application-level safe diagnostics and business behavior.
