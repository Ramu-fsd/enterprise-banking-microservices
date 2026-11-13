# Service Discovery 1.7 – OAuth2 Scopes and Role-Based Authorization

Java 21 / Spring Boot 4.1.2 / Spring Cloud 2025.1.4 learning project. It builds on the JWT-secured gateway and demonstrates authorization using OAuth2 scopes and application roles.

## Learning objectives

- Distinguish authentication from authorization
- Map JWT `scope` claims to `SCOPE_...` authorities
- Map JWT `roles` claims to `ROLE_...` authorities
- Protect routes using scope and role requirements
- Understand 401 versus 403 responses
- Keep business authorization in the backend service as well

## Architecture

```mermaid
flowchart LR
    Client[API Client + JWT] --> GW[API Gateway :8080]
    GW --> AUTH[JWT signature validation]
    AUTH --> CLAIMS[Map scope and roles to authorities]
    CLAIMS --> POLICY{Authorization policy}
    POLICY -->|customer.read| C[Customer Service :8081]
    POLICY -->|payment.read| P[Payment Service :8082]
    POLICY -->|PAYMENT_OPERATOR role| P
    C -. registration .-> E[Eureka :8761]
    P -. registration .-> E
```

## Applications

| Application | Port | Purpose |
|---|---:|---|
| Eureka Server | 8761 | Service registry |
| Customer Service | 8081 | Customer read API |
| Payment Service | 8082 | Payment read and create API |
| API Gateway | 8080 | JWT authentication and authorization |

## Run

Prerequisites: JDK 21 and Maven 3.9+.

Start each application in a separate terminal:

```powershell
cd eureka-server
mvn spring-boot:run
```

```powershell
cd customer-service
mvn spring-boot:run
```

```powershell
cd payment-service
mvn spring-boot:run
```

```powershell
cd api-gateway
mvn spring-boot:run
```

Wait until both backend services are registered at `http://localhost:8761`.

## Generate local test tokens

From the project root, generate a token with the default claims (all sample scopes and `PAYMENT_OPERATOR` role):

```powershell
.\scripts\generate-dev-token.ps1
```

Copy the token printed by the script:

```powershell
$token = "<PASTE_TOKEN_HERE>"
```

The script uses the same development-only HS256 secret configured in the gateway. The token expires after 15 minutes.

## Authorization exercises

### 1. Customer read scope

```powershell
curl.exe -i -H "Authorization: Bearer $token" http://localhost:8080/api/customers/CUST-AUTH-1001
```

Expected: `200 OK`.

### 2. Payment read scope

```powershell
curl.exe -i -H "Authorization: Bearer $token" http://localhost:8080/api/payments/PAY-AUTH-1001
```

Expected: `200 OK`.

### 3. Payment operator role

```powershell
curl.exe -i -X POST http://localhost:8080/api/payments `
  -H "Authorization: Bearer $token" `
  -H "Content-Type: application/json" `
  -d '{\"accountId\":\"ACC-1001\",\"amount\":2500.00,\"currency\":\"INR\"}'
```

Expected: `201 Created`.

### 4. Prove scope-based denial (403)

Generate a token with only customer read scope and no roles:

```powershell
.\scripts\generate-dev-token.ps1 -Scopes @("customer.read") -Roles @()
```

Copy that token into `$limitedToken`, then try:

```powershell
$limitedToken = "<PASTE_LIMITED_TOKEN_HERE>"
curl.exe -i -H "Authorization: Bearer $limitedToken" http://localhost:8080/api/payments/PAY-AUTH-1001
```

Expected: `403 Forbidden`. The token is valid (authentication succeeded), but it lacks `payment.read`.

### 5. Prove role-based denial (403)

Use a token that has scopes but no `PAYMENT_OPERATOR` role:

```powershell
.\scripts\generate-dev-token.ps1 -Scopes @("customer.read","payment.read","payment.write") -Roles @()
```

Then call the POST endpoint with that token. Expected: `403 Forbidden`.

## Gateway authorization policy

`api-gateway/src/main/java/com/ram/fintech/gateway/security/SecurityConfig.java` applies these rules:

| HTTP method and path | Required authority |
|---|---|
| GET `/api/customers/**` | `SCOPE_customer.read` |
| GET `/api/payments/**` | `SCOPE_payment.read` |
| POST `/api/payments/**` | `ROLE_PAYMENT_OPERATOR` |
| Other requests | Authenticated token |

The custom JWT converter reads:
- `scope`: space-delimited OAuth2 scope names, mapped to `SCOPE_...`
- `roles`: array of application roles, mapped to `ROLE_...`

## 401 versus 403

- **401 Unauthorized:** token is missing, malformed, expired, or has an invalid signature.
- **403 Forbidden:** token is valid, but the caller lacks the authority required by the route.

## Production architecture guidance

- Prefer an enterprise identity provider and asymmetric signing (for example RS256/ES256) with issuer/JWKS validation.
- Define scopes as API permissions (for example `customer.read`, `payment.read`, `payment.write`).
- Use roles to represent application responsibilities (for example `PAYMENT_OPERATOR`, `SUPERVISOR`, `AUDITOR`).
- Do not confuse a role with a resource-level permission. A payment operator may still be prohibited from viewing or modifying a payment outside their business unit.
- Enforce critical business authorization in the backend service, not only at the gateway.
- Validate issuer and audience; define token lifetime, key rotation, revocation and clock-skew policies.
- Never log bearer tokens or sensitive claims.
- Store secrets in Vault or a managed secrets service. The committed HS256 key is for local learning only.
- Use least privilege and deny by default.

This project demonstrates gateway route authorization. The sample backend endpoints do not independently validate JWTs; production services should be protected and enforce their own authorization boundary.

## Build

Run in each module:

```powershell
mvn clean test
```

## Git commit

From the `service-discovery` repository root:

```powershell
git add .
git commit -m "feat: add OAuth2 scope and role based gateway authorization"
```

## Next

Explore service-to-service authentication and authorization, including workload identity and mTLS.
