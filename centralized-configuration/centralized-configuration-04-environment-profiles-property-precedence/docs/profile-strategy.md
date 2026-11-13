# Profile Strategy

## Recommended profile names

Use stable, meaningful environment names:
- `local`
- `dev`
- `test`
- `uat` or `staging`
- `prod`

Avoid ambiguous profiles such as `new`, `blue`, `latest`, or profiles that encode temporary deployment slots without clear ownership.

## Shared and service-specific layers

- `application.yml`: common non-secret defaults.
- `application-{profile}.yml`: shared environment overrides.
- `{service}.yml`: service-specific defaults.
- `{service}-{profile}.yml`: service-specific environment overrides.

Example: `payment-service` with profile `prod` requests:

`/payment-service/prod`

Config Server can return shared and service-specific property sources. Inspect the returned sources and effective values; do not assume a merge order without checking your Spring Cloud Config version and backend setup.

## Promotion strategy

Promote the same application binary through local/dev/test/UAT/prod. Configuration revisions may be promoted through an approved tag or commit. Do not rebuild the service just to change a production endpoint or timeout.

## Profile activation

Set the active profile through deployment configuration (for example `SPRING_PROFILES_ACTIVE=prod`) or an approved application bootstrap mechanism. Avoid hard-coding `prod` into the packaged artifact.
