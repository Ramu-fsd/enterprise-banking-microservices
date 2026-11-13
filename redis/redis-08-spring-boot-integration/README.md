# 08 — Spring Boot Integration with Redis

This section is a standalone Java 21 / Spring Boot Maven project demonstrating production-minded Redis cache integration.

## Included project

`spring-boot-redis-cache/`

### Features
- Spring Boot REST API for customer profile lookup.
- Redis cache using Spring Cache abstraction.
- Cache-aside behavior with `@Cacheable`.
- Explicit invalidation using `@CacheEvict`.
- Update-and-refresh behavior using `@CachePut`.
- Configurable TTL and cache key prefix.
- Redis connection through Spring Data Redis.
- Actuator health endpoint.
- Unit tests for service/cache behavior with mocked dependencies.

> This is a learning example. The in-memory customer repository is a demo data source, not a production database. Replace it with an authoritative database repository for a real system.

## Requirements

- JDK 21
- Maven 3.9+
- Docker Desktop (for Redis)

## Run Redis

From the project folder:

```powershell
docker compose up -d redis
```

Or run Redis directly:

```powershell
docker run --name redis-spring-lab -p 6379:6379 -d redis:7
```

## Run the application

```powershell
mvn clean test
mvn spring-boot:run
```

Application base URL: `http://localhost:8080`

## API examples

Get customer:

```http
GET http://localhost:8080/api/customers/1001
```

Update customer:

```http
PUT http://localhost:8080/api/customers/1001
Content-Type: application/json

{
  "name": "Ravi Kumar",
  "segment": "PREMIUM"
}
```

Evict cache:

```http
DELETE http://localhost:8080/api/customers/1001/cache
```

Health:

```http
GET http://localhost:8080/actuator/health
```

## Verify cache behavior

Use Redis CLI:

```powershell
docker exec -it redis-spring-boot-cache redis-cli
```

Then inspect keys:

```redis
SCAN 0 MATCH customer-profile::*
```

Spring's cache key format is configured with the `customer-profile::` prefix. The exact physical key format can vary with cache configuration and serializer settings.

## Architecture

```mermaid
flowchart LR
    Client[REST Client] --> API[CustomerController]
    API --> Service[CustomerService]
    Service --> Cache[Spring Cache Abstraction]
    Cache --> Redis[(Redis)]
    Service --> Repo[CustomerRepository]
    Repo --> DB[(Demo in-memory data source)]
```

## Production considerations

1. Use a real database as the source of truth.
2. Choose TTL based on data freshness requirements.
3. Use explicit invalidation after writes where needed.
4. Consider cache stampede protection for hot keys.
5. Configure timeouts, connection pools, TLS, ACL credentials, and secret rotation.
6. Decide whether Redis failure should fail open or fail closed for each operation.
7. Avoid caching sensitive fields unless approved by data classification.
8. Add metrics for hit/miss ratio, latency, evictions, and Redis errors.
9. Use versioned keys or reliable event/outbox invalidation when multiple services update the same data.
10. Do not treat cache eviction as business-data deletion.

## Tests

The service tests use Mockito and do not require a running Redis instance. The integration application itself requires Redis to be available.

## Git

From the parent `redis` repository:

```powershell
git add 08-spring-boot-integration/
git commit -m "feat(redis): add Spring Boot cache integration"
git push
```
