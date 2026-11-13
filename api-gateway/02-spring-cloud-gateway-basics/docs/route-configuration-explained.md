# Route Configuration Explained

A Spring Cloud Gateway route is composed of an ID, a predicate, optional filters and a destination URI.

## Account route

```java
.route("account-service-route", route -> route
    .path("/api/accounts/**")
    .filters(filters -> filters.stripPrefix(1))
    .uri("http://localhost:8081"))
```

- Route ID: `account-service-route`.
- Predicate: matches request paths beginning `/api/accounts/`.
- Filter: removes the first path segment (`api`).
- Destination: Account Service on port 8081.

Request transformation:

```text
Incoming: /api/accounts/1001
After StripPrefix=1: /accounts/1001
Upstream: http://localhost:8081/accounts/1001
```

The customer route follows the same pattern.

## Why use configuration properties?

The destination URLs are externalized in `application.yml`, so local, test and container environments can provide different service endpoints without changing Java code.

## Production considerations

For later modules, replace fixed local URLs with service discovery/load balancing where appropriate, and add explicit authentication, authorization, timeouts, rate limits, observability and route configuration governance.
