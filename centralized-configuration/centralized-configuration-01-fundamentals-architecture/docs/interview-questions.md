# Senior Java / Solution Architect Interview Questions

1. **Why Spring Cloud Config?** Externalize environment-specific properties, promote one artifact, and gain versioned review/rollback. Keep safe local defaults where appropriate.
2. **How does Config Server identify configuration?** Typically application name, active profile, and label.
3. **Where do passwords live?** Vault or the enterprise secret manager, never plaintext in Git.
4. **What if Config Server is unavailable at startup?** Behavior depends on client configuration. Decide whether startup fails or safe last-known-good config is allowed; test it.
5. **Can every property refresh dynamically?** No. Identify refresh-safe properties and restart when bean/resource lifecycle requires it.
6. **How do you secure Config Server?** Private network, TLS, service authentication, per-service authorization, protected Git, audit, and restricted management endpoints.
7. **How do you roll back a bad change?** Revert or select a known-good immutable Git revision, refresh/restart safely, and verify metrics.
8. **How do you support 100 services?** Clear repository ownership/layout, shared defaults only where useful, per-service/environment overlays, CI validation, HA, and access boundaries.
9. **Configuration vs feature management?** Runtime settings vs targeted capability exposure with rollout, audit, and kill-switch governance.
10. **How do you prevent a config outage?** Validate, test, canary, limit blast radius, retain known-good revisions, and define rollback.
