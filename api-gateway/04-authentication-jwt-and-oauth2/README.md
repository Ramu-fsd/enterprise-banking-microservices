# 04 — Authentication, JWT and OAuth2

A runnable Java 21 / Spring Boot / Spring Cloud Gateway learning project demonstrating OAuth2 Resource Server JWT validation at the API Gateway, scope-based route protection, and downstream authorization boundaries.

## Architecture

```text
Client
  | Authorization: Bearer <access-token>
  v
API Gateway :8080
  |-- Spring Security OAuth2 Resource Server
  |-- Validate signature, issuer, timestamps, audience
  |-- Enforce route scopes
  |-- Forward request after successful authentication
  v
Account Service :8081 / Customer Service :8082
  |-- Must still enforce domain authorization and ownership
```

The gateway is a resource server. It validates access tokens; it does not issue tokens. A separate Authorization Server / enterprise Identity Provider issues tokens.

## Technology baseline

- Java 21
- Spring Boot 3.4.4
- Spring Cloud 2024.0.1
- Spring Cloud Gateway WebFlux
- Spring Security OAuth2 Resource Server
- Maven multi-module build

Keep the Spring Boot and Spring Cloud versions aligned with Sections 02 and 03. Verify compatibility before upgrading.

## Project structure

```text
04-authentication-jwt-and-oauth2/
├── README.md
├── pom.xml
├── gateway-service/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/ram/fintech/gateway/
│       │   ├── GatewayApplication.java
│       │   ├── config/SecurityConfig.java
│       │   └── security/AudienceValidator.java
│       └── resources/application.yml
├── account-service/
│   ├── pom.xml
│   └── src/main/java/com/ram/fintech/account/
│       ├── AccountServiceApplication.java
│       └── AccountController.java
├── customer-service/
│   ├── pom.xml
│   └── src/main/java/com/ram/fintech/customer/
│       ├── CustomerServiceApplication.java
│       └── CustomerController.java
├── scripts/
│   ├── run-all.ps1
│   └── test-authentication.ps1
└── docs/
    ├── jwt-validation-flow.md
    ├── oauth2-and-pingfederate.md
    └── security-design-checklist.md
```

## Configure an identity provider

Set these environment variables in the gateway terminal before startup:

```powershell
$env:SECURITY_JWT_ISSUER_URI = "https://your-idp.example.com/oauth2/default"
$env:SECURITY_JWT_AUDIENCE = "banking-api"
```

Replace the example issuer with the exact issuer URI from your identity provider's discovery metadata. The identity provider must issue signed JWT access tokens containing the expected audience and scopes.

Do not put client secrets, private keys or production tokens in source control.

## Run

Start the two backend services:

```powershell
mvn -pl account-service spring-boot:run
mvn -pl customer-service spring-boot:run
```

Start the gateway in another terminal after setting the environment variables:

```powershell
$env:SECURITY_JWT_ISSUER_URI = "https://your-idp.example.com/oauth2/default"
$env:SECURITY_JWT_AUDIENCE = "banking-api"
mvn -pl gateway-service spring-boot:run
```

Build all modules:

```powershell
mvn clean package
```

## Required token claims

The access token should include:
- `iss`: trusted issuer URI.
- `sub`: authenticated subject.
- `exp`: expiration time.
- `aud`: includes `banking-api` (or configured audience).
- `scope` or `scp`: includes the required scopes, such as `accounts.read` or `customers.read`.

Spring Security's default scope converter maps scopes to authorities prefixed with `SCOPE_`.

## Test

Obtain a real access token from your configured identity provider using an approved OAuth2 flow. Then:

```powershell
$token = "<paste-short-lived-access-token-here>"

Invoke-RestMethod `
  -Headers @{ Authorization = "Bearer $token" } `
  http://localhost:8080/api/accounts/1001

Invoke-RestMethod `
  -Headers @{ Authorization = "Bearer $token" } `
  http://localhost:8080/api/customers/2001
```

The account route requires `SCOPE_accounts.read`; the customer route requires `SCOPE_customers.read`.

No token or an invalid token should result in HTTP 401. A valid token without the required scope should result in HTTP 403.

## Security boundaries

- Gateway authentication is not the same as business authorization.
- Account Service must verify the authenticated caller is entitled to access the requested account.
- Do not trust arbitrary `X-User-Id`, `X-Roles` or similar client headers.
- If downstream services need identity context, use a deliberate trusted propagation design (for example, token relay or signed internal identity context), not raw client headers.
- This local learning module does not implement token issuance, login UI, mTLS, service-to-service identity or account ownership.

## Local testing note

This project requires a reachable JWT issuer/JWK endpoint. It will not start successfully with the placeholder issuer. Configure a real development/test IdP before running the gateway. Mock JWT tests are suitable for automated tests; they do not replace end-to-end issuer validation.

## Author

**Ramu Boya**  
GitHub: https://github.com/ramu-fsd  
LinkedIn: https://www.linkedin.com/in/ramuboya
