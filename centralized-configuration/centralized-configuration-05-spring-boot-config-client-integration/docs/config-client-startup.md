# Config Client startup and import

## Modern Config Data approach

Spring Boot 2.4+ uses Config Data imports. This lab uses:

```yaml
spring:
  config:
    import: "configserver:http://localhost:8890"
```

At startup, the client contacts Config Server and requests configuration using its application name and active profile. Here those values are `account-service` and `dev`.

## Required versus optional

- `configserver:`: remote configuration is required; startup fails if it cannot be loaded.
- `optional:configserver:`: the application may continue when Config Server cannot be reached.

Optional mode is not automatically safer. A banking service starting with incomplete defaults can be more dangerous than failing fast. Define explicit defaults, readiness behavior, and operational policy.

## Profile selection

Default profile is `dev` in this lab. Override it in PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE = "test"
mvn spring-boot:run
```

Add the matching `account-service-test.yml` to the config repository before starting. Clear the variable afterward with `Remove-Item Env:SPRING_PROFILES_ACTIVE`.
