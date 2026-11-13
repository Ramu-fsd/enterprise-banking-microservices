# Typed configuration: @ConfigurationProperties and @Value

## @ConfigurationProperties

`AccountProperties` binds the `account.*` hierarchy into a typed Java object. This is preferable for a group of related settings because it gives a cohesive configuration model and is easier to validate and test.

Mapped values in this lab:
- `account.service-name`
- `account.environment`
- `account.inquiry.max-page-size`
- `account.inquiry.cache-ttl-seconds`
- `account.transfer.daily-limit`

Spring Boot's relaxed binding maps kebab-case YAML keys to Java camelCase properties.

## @Value

The controller also injects `platform.api.default-page-size` with a fallback value of 20. The remote shared configuration sets it to 25.

## Exercise
1. Change the development transfer limit in `account-service-dev.yml`.
2. Commit the configuration change in `config-repo`.
3. Restart the client and call `/api/accounts/config`.
4. Compare the returned value with the Config Server endpoint.
5. Add Jakarta Bean Validation constraints and `@Validated` to reject invalid limits.
