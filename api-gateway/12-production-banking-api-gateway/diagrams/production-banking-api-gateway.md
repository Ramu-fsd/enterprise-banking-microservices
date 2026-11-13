# Production Banking API Gateway — High-Level Design

## Logical architecture

```mermaid
flowchart TB
    subgraph Channels["Consumer and partner channels"]
      WEB["Web / mobile apps"]
      PARTNER["Institutional / partner clients"]
      INTERNAL["Internal applications"]
    end

    DNS["Enterprise DNS / Infoblox"]
    WAF["AWS WAF / edge protection"]
    ALB["AWS Application Load Balancer"]
    ROUTER["OpenShift Router / Route"]
    GW["Spring Cloud Gateway replicas on ROSA"]
    IDP["PingFederate / OIDC provider"]
    VAULT["Vault + internal PKI"]
    REDIS[("Redis rate-limit state")]
    subgraph Domain["Banking domain services on ROSA"]
      ACCOUNT["Account Service"]
      CUSTOMER["Customer / Party Service"]
      PAYMENT["Payment Service"]
    end
    DB[("Domain databases / ledger")]
    OUTBOX[("Transactional outbox")]
    KAFKA[["Kafka event platform"]]
    OBS["Splunk + Prometheus + Grafana + tracing"]

    WEB --> DNS
    PARTNER --> DNS
    INTERNAL --> DNS
    DNS --> WAF --> ALB --> ROUTER --> GW
    GW -. "OIDC/JWKS validation" .-> IDP
    GW -. "mTLS identity / cert lifecycle" .-> VAULT
    GW --> REDIS
    GW --> ACCOUNT
    GW --> CUSTOMER
    GW --> PAYMENT
    ACCOUNT --> DB
    CUSTOMER --> DB
    PAYMENT --> DB
    PAYMENT --> OUTBOX --> KAFKA
    ACCOUNT -. "logs / metrics / traces" .-> OBS
    CUSTOMER -. "logs / metrics / traces" .-> OBS
    PAYMENT -. "logs / metrics / traces" .-> OBS
    GW -. "logs / metrics / traces" .-> OBS
```

## Deployment boundaries and ownership

| Layer | Responsibility | Important boundary |
|---|---|---|
| DNS | Resolve public or enterprise API hostname | DNS is not an authorization control |
| WAF / edge | L7 threat filtering, managed rules, bot/abuse controls | Does not replace JWT validation or domain authorization |
| ALB | L4/L7 ingress distribution and TLS policy as designed | Avoid duplicating gateway business policies here |
| OpenShift Route / router | Expose approved cluster service | Restrict route and network exposure according to platform policy |
| Spring Cloud Gateway | Route selection, token validation, quotas, header normalization, bounded resilience, correlation | No business transaction or ledger ownership |
| Domain services | Object-level authorization, business rules, idempotency, transaction boundaries | Must not trust caller-supplied identity headers |
| Database / ledger | Authoritative financial state | Redis cache is never authoritative |
| Kafka | Asynchronous event distribution | Use outbox and idempotent consumers for reliable processing |

## Network and trust zones

1. **External zone:** browsers, mobile apps, and partner systems connect using TLS. Browser applications do not hold internal mTLS certificates.
2. **Edge zone:** WAF and ALB enforce perimeter controls and distribute traffic.
3. **Cluster ingress zone:** OpenShift router exposes only approved services.
4. **Application zone:** gateway-to-service traffic uses mTLS where required by the platform trust model.
5. **Data zone:** domain services access databases, Redis, and Kafka through private endpoints and least-privilege identities.
6. **Management zone:** Vault, PKI, CI/CD, monitoring, and administrative endpoints are isolated from public traffic.

## Authentication and authorization

- Use OAuth2/OIDC access tokens issued by PingFederate or the enterprise IdP.
- Validate signature, issuer, expiry, not-before, audience, and permitted algorithms.
- Enforce route-level scopes as a coarse gate; e.g. `accounts.read` or `payments.write`.
- Domain services perform object-level checks: account ownership, customer relationship, entitlements, transaction limits, sanctions/fraud decisions, and maker-checker rules as applicable.
- Do not trust `X-User`, `X-Roles`, or `X-Client-Id` merely because they arrived in an HTTP header. Strip inbound identity headers and create trusted context from verified claims or a signed internal token.
- Use mTLS for gateway-to-service and service-to-service trust. Manage certificates through internal PKI/Vault integration and rotate before expiry.
- Keep browser-to-edge TLS separate from internal mTLS. A public browser normally authenticates with OAuth/OIDC, not the organization's internal client certificate.

## Routing policy examples

| Public route | Backend | Method policy | Coarse scope | Notes |
|---|---|---|---|---|
| `/api/v1/accounts/**` | Account Service | GET | `accounts.read` | Read-only route |
| `/api/v1/customers/**` | Customer Service | GET | `customers.read` | PII minimization |
| `/api/v1/payments` | Payment Service | POST | `payments.write` | Idempotency key required |
| `/api/v1/payments/{id}` | Payment Service | GET | `payments.read` | Object-level authorization in service |

Route examples are illustrative. Use explicit method/path allowlists for sensitive operations.

## Rate limiting and abuse protection

- Apply coarse edge quotas by verified client/application identity, route, and risk tier.
- Apply stricter limits to authentication, payment initiation, password reset, and expensive search endpoints.
- Redis can share token-bucket state across gateway replicas; set bounded timeouts and define a deliberate Redis outage policy.
- For critical payment operations, domain-level velocity and fraud controls must remain independent of gateway quotas.
- Do not use caller-supplied `X-Client-Id` as a production identity key unless a trusted upstream has authenticated and overwritten it.

## Resilience and consistency

- Set connection, response, and overall request deadlines from an end-to-end latency budget.
- Retry only safe/idempotent operations by default. Payment POST retry requires an idempotency contract and service-side deduplication.
- Use circuit breakers and bulkheads to contain downstream failure.
- Avoid gateway fan-out to many services for a single synchronous request.
- For asynchronous processing, commit business state and outbox event in one database transaction, then relay to Kafka.
- Cache only suitable read models; define TTL, invalidation, and stale-data tolerance per data classification.

## Availability and disaster recovery

- Run multiple gateway replicas across failure domains / AZs, spread pods, and use readiness/liveness probes.
- Use HPA based on CPU plus meaningful request/concurrency metrics where available; set resource requests/limits and PDB.
- Keep gateway stateless; externalize only the minimum shared state (e.g. distributed quotas).
- Test node/AZ loss, Redis degradation, IdP/JWKS unavailability, downstream outage, Kafka lag, certificate expiry, and regional recovery.
- Define RTO/RPO with business owners. A gateway failover does not itself guarantee payment-system recovery.
