# 04 — Environment Profiles and Property Precedence

A practical guide to environment-specific Spring configuration for banking microservices.

## Learning goals
- Model local, dev, test, staging, and production profiles.
- Understand shared defaults, service-specific properties, and environment overrides.
- Understand how Spring Boot resolves property sources.
- Avoid configuration drift and accidental production overrides.
- Apply profile and precedence practices to OpenShift deployments.

## Contents
- `config-repo/` — sample shared and service-specific YAML for several environments.
- `docs/profile-strategy.md` — profile naming and promotion model.
- `docs/property-precedence.md` — precedence concepts and troubleshooting.
- `docs/configuration-examples.md` — account/payment/customer examples.
- `docs/openshift-profile-activation.md` — profile activation in Kubernetes/OpenShift.
- `docs/anti-patterns-and-validation.md` — common mistakes and controls.
- `examples/property-resolution-exercise.md` — hands-on exercise.

## Key principle

Keep the same application artifact across environments. Use profiles and deployment-provided values for environment differences. Keep secrets in Vault or the approved secret manager, not in these YAML files.

## Note on precedence

Spring Boot property-source precedence can vary with version and configuration-loading mechanism. This section teaches the practical model and troubleshooting approach; always verify the effective property sources for the exact Spring Boot/Spring Cloud versions in use.
