# Banking and Fintech Use Cases

## Payment timeout policy
Centralize non-secret connect/read timeouts, pool sizes, and safe-read retry limits. Require service-owner review and performance evidence. Never enable unsafe payment retries through a generic config change.

## Database connection pools
Centralize environment-specific pool sizing and non-secret datasource properties; retrieve credentials from Vault. Estimate aggregate connections as `pool size per pod × maximum pod replicas`, then include batch jobs and other clients in the database budget.

## Feature rollout
High-risk payment or ledger behavior needs an audited feature-management process and explicit kill-switch ownership. A YAML property is not a substitute for business approval or entitlement checks.

## Partner integration
Partner URLs and timeouts may be configuration. Client secrets, signing keys, and private certificates belong in a secret manager or PKI system.

## Production change control
1. Service owner raises a pull request with rationale.
2. Review dependency SLA, latency budget, and capacity impact.
3. CI validates syntax and policy.
4. Merge and tag the approved revision.
5. Canary a small group of instances.
6. Observe latency, errors, and saturation.
7. Roll forward or revert to the known-good revision.
8. Record the change in the operational audit trail.
