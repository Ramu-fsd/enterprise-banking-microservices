# Architecture Exercise: Centralized Configuration for Banking

You operate 40 Spring Boot microservices across development, test, staging, and production on OpenShift on AWS. Account, customer, and payment services share observability defaults but have different database pools, partner endpoints, and timeout policies. Vault stores secrets.

## Tasks
1. Propose a Git layout for shared, service-specific, and environment-specific properties.
2. Draw Config Server and Config Client topology.
3. Explain how Payment Service retrieves its production profile.
4. Define behavior if Config Server is unavailable during a rolling deployment.
5. Explain review, canary, monitoring, and rollback for a timeout change.
6. Identify refreshable properties and those requiring restart.
7. Explain secret retrieval without Git storage.
8. Define metrics and alerts for config failures.

## Review checklist
- [ ] Service/environment ownership is clear.
- [ ] No plaintext secrets in Git.
- [ ] Least-privilege configuration access.
- [ ] Versioned and reviewed changes.
- [ ] Explicit startup fallback/fail-fast behavior.
- [ ] Config Server is highly available.
- [ ] Safe refresh and rollback procedure.
- [ ] No sensitive values in logs or Actuator.
- [ ] Lower-environment validation and production canary.
- [ ] Runbook and service ownership documented.
