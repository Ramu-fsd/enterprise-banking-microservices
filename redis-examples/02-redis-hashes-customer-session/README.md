# 02 — Redis Hashes: Customer Session and Profile Attributes

**Java 21 · Spring Boot 3.5 · Spring Data Redis · Redis Hashes**

Demonstrates Redis Hash operations for a short-lived customer session. A Redis Hash stores multiple field/value pairs under one key, allowing an individual field to be read or updated without replacing the whole serialized object.

## Banking use case

A digital banking session may hold non-authoritative, short-lived context such as:
- customer reference
- authenticated channel
- device/session metadata
- selected language
- last activity timestamp

Do not store passwords, OTPs, access tokens, PINs, or sensitive authentication secrets in this demo. Production session design requires security review, encryption controls, access restrictions, and explicit retention.

## Redis key design

```text
customer:session:{sessionId}
  customerId       -> CUST-1001
  channel          -> MOBILE
  language         -> en-IN
  lastActivity     -> 2026-11-06T10:00:00Z
```

Example commands:

```text
HSET customer:session:S-100 customerId CUST-1001 channel MOBILE language en-IN
HGET customer:session:S-100 customerId
HGETALL customer:session:S-100
HDEL customer:session:S-100 language
EXPIRE customer:session:S-100 1800
TTL customer:session:S-100
```

## Run locally (Windows PowerShell)

```powershell
cd D:\MY-DEVELOPMENT\07-microservices\enterprise-banking-microservices\redis-examples\02-redis-hashes-customer-session
docker compose up -d
mvn spring-boot:run
```

Application: `http://localhost:8092`

## API examples

Create a session:

```powershell
$body = @{
  attributes = @{
    customerId = "CUST-1001"
    channel = "MOBILE"
    language = "en-IN"
    lastActivity = "2026-11-06T10:00:00Z"
  }
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri "http://localhost:8092/api/customer-sessions/SESSION-1001" `
  -ContentType "application/json" -Body $body
```

Read all fields:

```powershell
Invoke-RestMethod "http://localhost:8092/api/customer-sessions/SESSION-1001"
```

Update one field:

```powershell
$update = @{ value = "WEB" } | ConvertTo-Json
Invoke-RestMethod -Method Patch `
  -Uri "http://localhost:8092/api/customer-sessions/SESSION-1001/attributes/channel" `
  -ContentType "application/json" -Body $update
```

Delete one field or the entire session:

```powershell
Invoke-RestMethod -Method Delete "http://localhost:8092/api/customer-sessions/SESSION-1001/attributes/language"
Invoke-RestMethod -Method Delete "http://localhost:8092/api/customer-sessions/SESSION-1001"
```

## What to observe

- `HSET`/`putAll` writes multiple fields in one hash.
- Updating a field does not require serializing and replacing the entire object.
- `HGETALL` returns all stored fields.
- The example applies a 30-minute TTL and refreshes the TTL after a field update.
- Redis expiration is key-level for the hash, not per individual hash field in this design.

## Tests

```powershell
mvn test
```

Tests mock Redis and verify hash writes and TTL configuration. They do not require a running Redis server.

## Production considerations

- A Redis Hash is not a replacement for the authoritative customer database.
- Avoid storing credentials, OTPs, PINs, or sensitive tokens in plain Redis values.
- Define idle timeout and absolute session lifetime separately where required.
- Consider atomicity if creating a hash and setting its expiry must be guaranteed together; use a Lua script or another appropriate atomic pattern if needed.
- Use ACLs, private networking, TLS where supported, and bounded client timeouts.
- The sample refreshes the full 30-minute TTL on field update. Decide whether that matches your security/session policy.
- Add validation and authorization so a caller can only access its own session.

## License

MIT — Copyright (c) 2026 Ramu Boya.
