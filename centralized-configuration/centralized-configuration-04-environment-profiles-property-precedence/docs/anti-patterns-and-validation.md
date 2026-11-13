# Anti-patterns and Validation

## Common anti-patterns
- Hard-coding `prod` profile in the JAR.
- Storing passwords in `application-prod.yml`.
- Repeating the same values in every service file.
- Using environment variables to override everything without ownership.
- Allowing local developer settings to enter production.
- Assuming a configuration refresh updates every bean.
- Raising database pool sizes without checking aggregate connection capacity.
- Enabling payment retries through configuration without idempotency guarantees.

## Validation gates
- YAML syntax and schema validation.
- Required property checks per environment.
- Secret scanning.
- Allowed profile names and environment policy.
- Numeric range checks for timeouts, pool sizes, and page limits.
- Review of changes to security-sensitive or payment-related properties.
- Canary and rollback plan for production changes.
