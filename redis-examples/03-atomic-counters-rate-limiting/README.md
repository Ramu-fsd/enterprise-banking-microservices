# 03 — Atomic Counters: Redis API Rate Limiting

**Java 21 · Spring Boot 3.5 · Spring Data Redis · Lua · Docker**

This module implements a fixed-window rate limiter backed by a Redis counter. It uses one Lua script to increment the counter and set its expiry atomically.

## Banking API use case

Protect a payment-status endpoint from excessive calls by one client application. The example permits **5 requests per 60-second window per `X-Client-Id`**.

## Request flow

```mermaid
sequenceDiagram
  participant Client
  participant API as Spring Boot API
  participant RL as Rate Limiter
  participant Redis
  Client->>API: GET /api/payments/status
  API->>RL: check(clientId, 5, 60)
  RL->>Redis: EVAL INCR + EXPIRE
  Redis-->>RL: counter
  alt count <= 5
    RL-->>API: allowed
    API-->>Client: 200 OK
  else count > 5
    RL-->>API: rejected
    API-->>Client: 429 Too Many Requests
  end
```

## Run locally (Windows PowerShell)

```powershell
cd D:\MY-DEVELOPMENT\07-microservices\enterprise-banking-microservices\redis-examples\03-atomic-counters-rate-limiting
docker compose up -d
mvn spring-boot:run
```

Application: `http://localhost:8093`

## Try it

Send six requests using the same client ID:

```powershell
1..6 | ForEach-Object {
  try {
    Invoke-WebRequest -Uri "http://localhost:8093/api/payments/status" `
      -Headers @{ "X-Client-Id" = "mobile-banking-app" } `
      -UseBasicParsing | Select-Object StatusCode, Content
  }
  catch {
    $_.Exception.Response.StatusCode.value__
  }
}
```

Expected behavior: first five requests return HTTP 200; the sixth returns HTTP 429. The counter expires at the end of the 60-second fixed window.

Use a different client ID to test an independent quota.

## Redis key design

```text
rate-limit:{clientId}:{windowNumber}
```

The window number is derived from epoch seconds divided by the configured window size. Redis key expiry bounds counter lifetime.

## Why Lua?

A naive implementation performs `INCR` and `EXPIRE` as separate network commands. If the process fails between them, the counter may remain without a TTL. The Lua script executes both operations atomically on Redis: increment, then set expiry only when the counter is first created.

## Tests

```powershell
mvn test
```

Unit tests mock Redis and validate allowed/rejected decisions. They do not require a Redis server.

## Production considerations

- This is a fixed-window algorithm. It can allow a burst around a window boundary. Consider sliding-window or token-bucket algorithms when smoother traffic shaping is required.
- Use a trusted authenticated client identity; do not blindly trust a public caller-supplied header.
- Include tenant, API, and operation in the key design where quotas differ.
- Define behavior when Redis is unavailable: fail open or fail closed based on endpoint risk and business policy.
- Add gateway-level controls as defense in depth; application-level limits do not replace edge protection.
- For a multi-region deployment, define whether limits are region-local or globally coordinated.
- Do not use this sample as a payment authorization or fraud decision system.
- The counter is shared through Redis, so separate application instances observe the same keyspace when configured against the same Redis deployment.

## License

MIT — Copyright (c) 2026 Ramu Boya.
