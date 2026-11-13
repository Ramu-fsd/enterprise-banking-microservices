# Configuration Repository Strategy

## Recommended layout

```text
banking-config/
├── application.yml
├── account-service.yml
├── account-service-dev.yml
├── account-service-uat.yml
├── account-service-prod.yml
├── payment-service.yml
├── payment-service-dev.yml
├── payment-service-uat.yml
└── payment-service-prod.yml
```

## Branch and label strategy
- Use protected branches and reviewed pull requests.
- Use immutable Git commit IDs or release labels for controlled deployments.
- Keep promotion between environments traceable.
- Avoid environment-specific drift that cannot be explained by a reviewed change.
- Retain rollback references and identify the configuration version deployed by each service.

## Governance checks
- YAML parse and schema validation.
- Required-key and allowed-value checks.
- Secret scanning and policy-as-code.
- Compatibility tests against service versions.
- Review ownership for payment limits, fraud rules, authentication, and data retention settings.

## Configuration categories
- Operational: timeouts, pool sizes, retry limits.
- Business: approved transaction thresholds and feature toggles.
- Integration: non-secret service endpoints and topic names.
- Security-sensitive but non-secret: policy identifiers and algorithm selection.
- Secrets: never store here; use Vault.
