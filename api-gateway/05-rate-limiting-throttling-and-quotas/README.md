# 05 — Rate Limiting, Throttling and Quotas

A focused Spring Cloud Gateway lab for protecting banking APIs with Redis-backed token-bucket rate limiting.

## Technology baseline
- Java 21
- Spring Boot 3.4.4
- Spring Cloud 2024.0.1
- Spring Cloud Gateway (WebFlux)
- Reactive Redis / Redis 7
- Maven multi-module build

## Architecture

```mermaid
flowchart LR
  C[API Client] -->|X-Client-Id + request| G[Spring Cloud Gateway :8080]
  G --> K[Client KeyResolver]
  G <--> R[(Redis rate-limit state)]
  G -->|allowed| A[Account Service :8081]
  G -->|allowed| U[Customer Service :8082]
  G -->|limit exceeded| H[HTTP 429]
```

The gateway uses Spring Cloud Gateway's Redis `RequestRateLimiter` filter. Redis stores token-bucket state for each resolved key. Requests that exceed the configured burst/rate receive HTTP 429 and do not reach the downstream service.

## Run locally (PowerShell)

From this directory:

```powershell
docker compose up -d redis
mvn clean package
mvn -pl gateway-service -am spring-boot:run
```

In separate terminals:

```powershell
mvn -pl account-service spring-boot:run
mvn -pl customer-service spring-boot:run
```

Or use the helper script:

```powershell
.\scripts\run-services.ps1
```

## Try it

The demo key resolver reads `X-Client-Id`. This is deliberately simple for learning. In production, never trust a client-supplied identity header: authenticate the request first, overwrite/derive the key from a verified JWT claim or authenticated principal, and prevent clients from spoofing it.

```powershell
1..8 | ForEach-Object {
  try {
    $r = Invoke-WebRequest -Uri "http://localhost:8080/api/accounts/1001" -Headers @{"X-Client-Id"="mobile-app"} -UseBasicParsing
    "$($_): $($r.StatusCode) $($r.Content)"
  } catch {
    "$($_): $([int]$_.Exception.Response.StatusCode) rate limited or failed"
  }
}
```

The account route is configured with a token bucket of 2 replenished tokens per second and a burst capacity of 5. Exact outcomes depend on request timing and Redis state. Wait a few seconds and retry. Use a different `X-Client-Id` to demonstrate separate demo buckets.

## Configuration concepts

| Setting | Meaning |
|---|---|
| `replenishRate` | Tokens added per second |
| `burstCapacity` | Maximum bucket capacity; allows short bursts |
| `requestedTokens` | Tokens consumed per request (default 1) |
| Key resolver | Chooses the identity whose bucket is charged |

This is a rate limiter, not a complete commercial quota/billing system. Daily/monthly quotas, plan entitlements, durable usage accounting and customer-visible quota reporting generally need additional storage and policy services.

## Banking design guidance

- Apply limits by authenticated client, user, tenant, API product and operation where appropriate.
- Use stricter policies for OTP, login, payment initiation and expensive search endpoints.
- Separate abuse protection (short-window throttling) from contractual quotas (daily/monthly consumption).
- Return HTTP 429 consistently; consider a documented `Retry-After` policy at the edge.
- Avoid high-cardinality or attacker-controlled keys.
- Decide explicitly whether Redis failure is fail-open or fail-closed. This lab uses the gateway filter's normal Redis dependency; production behavior must be tested and operationally agreed.
- Rate limiting does not replace authorization, fraud controls, idempotency or account-level transaction limits.

## Useful commands

```powershell
docker compose ps
docker compose logs -f redis
docker compose exec redis redis-cli INFO stats
docker compose exec redis redis-cli DBSIZE
```

## Tests and learning exercises

```powershell
mvn test
```

1. Change the account route to `replenishRate: 1` and `burstCapacity: 3`.
2. Add a separate stricter customer route.
3. Implement a principal-based key resolver after adding OAuth2 resource-server security.
4. Design a tenant + client composite key and discuss key cardinality.
5. Define an operational policy for Redis unavailability and test it.
6. Explain why a per-IP limiter alone is insufficient for authenticated banking APIs.

## Interview checkpoints

- Explain token bucket versus leaky bucket and fixed/sliding windows.
- Distinguish rate limiting, throttling, concurrency limiting and business quotas.
- Explain how Redis allows multiple gateway replicas to share rate-limit state.
- Explain 429 handling, retry behavior and why clients must use exponential backoff with jitter.
- Explain why client identity must come from a trusted authentication context.
