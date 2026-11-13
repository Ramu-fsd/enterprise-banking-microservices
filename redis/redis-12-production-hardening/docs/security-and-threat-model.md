# Security and Threat Model

## Trust boundaries

```text
Client --HTTPS + OAuth2 access token--> Spring Security resource server
  --> Transfer service
       |--> PostgreSQL (system of record)
       |--> Redis (cache / rate limit)
       `--> Kafka (at-least-once event transport)
```

## JWT validation
Validate the cryptographic signature, trusted issuer (`iss`), expiry (`exp`), not-before (`nbf`) and required audience (`aud`). Map scopes/roles according to the identity provider. Authentication is not authorization: derive the caller from the authenticated principal and verify access to the source account. Never trust a caller-supplied user ID as proof of identity.

## Threats and controls

| Threat | Control |
|---|---|
| Forged or expired token | Signature and time-claim validation |
| Token intended for another API | Audience validation |
| Horizontal privilege escalation | Scope/role checks and account ownership |
| Duplicate transfer | Unique idempotency key and stored result |
| Same key with changed payload | Canonical request hash and HTTP 409 |
| SQL injection | Parameterized queries |
| Redis exposure | Private network, ACL, TLS and least privilege |
| Kafka replay | Stable event ID and idempotent consumer |
| Sensitive data leakage | Structured redaction and log review |
| Denial of service | Rate limits, quotas, bounded queues and timeouts |

## Configuration
Set `SECURITY_JWT_ISSUER_URI` and `SECURITY_JWT_AUDIENCE` through environment configuration or a secret/configuration manager. Never commit production credentials or private keys. Adapt claim mapping to your enterprise IdP (for example, PingFederate).
