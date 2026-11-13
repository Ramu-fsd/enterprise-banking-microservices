# Configuration Repository Structure

Recommended layout:

```text
banking-config-repo/
├── application.yml
├── application-dev.yml
├── application-prod.yml
├── account-service.yml
├── account-service-dev.yml
├── account-service-prod.yml
├── payment-service.yml
├── payment-service-prod.yml
├── customer-service.yml
└── customer-service-prod.yml
```

Naming:
- `application.yml`: shared defaults only.
- `application-{profile}.yml`: shared environment overrides.
- `{application}.yml`: service-specific defaults.
- `{application}-{profile}.yml`: service/environment overrides.

Use consistent `spring.application.name` and profile names across deployments and config filenames. Avoid giant shared files, duplicated defaults, ambiguous profiles, secrets in Git, and unowned production settings.

Each service team owns its service properties; platform owns shared defaults and guardrails; security owns secret-handling and production access policy.
