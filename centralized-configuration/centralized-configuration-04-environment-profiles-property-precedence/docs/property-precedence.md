# Spring Boot Property Precedence

Spring Boot has multiple property sources. Common sources include:
- Packaged defaults in `application.yml`.
- Profile-specific configuration.
- Config Data imported from external configuration sources, including Config Server.
- OS environment variables.
- Java system properties.
- Command-line arguments.
- Test-specific property sources.

The exact precedence depends on Spring Boot version and the loading mechanism. Do not rely on a generic list as a substitute for checking the exact application.

## Practical troubleshooting method

1. Confirm the running artifact version.
2. Confirm active profiles (`local`, `dev`, `uat`, `prod`).
3. Confirm Config Client application name and label.
4. Inspect Config Server response and property-source names.
5. Inspect effective non-secret values through a secured diagnostic path.
6. Check environment variables, JVM arguments, and command-line overrides.
7. Confirm whether a refresh/restart is required.
8. Never expose passwords, tokens, or private material while diagnosing.

## Environment variables

Spring Boot relaxed binding commonly maps:

`PAYMENT_OUTBOUND_RESPONSE_TIMEOUT_MS`

to:

`payment.outbound.response-timeout-ms`

Use explicit deployment manifests and avoid accidental duplicate overrides across Config Server, ConfigMaps, environment variables, and command-line arguments.
