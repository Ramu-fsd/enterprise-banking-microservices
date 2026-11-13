# 07 - API Gateway and Edge Patterns

## 1. Purpose and placement

An API gateway is an edge component that provides a controlled entry point for client requests. It can route requests to backend services and apply cross-cutting policies such as authentication, authorization integration, rate limiting, request validation, observability, and protocol translation.

A gateway is not a replacement for sound service boundaries, business logic, or network security. Keep business decisions in the domain-owning service unless there is a clear edge concern.

Typical enterprise request path:

```mermaid
flowchart LR
    C[Browser / Mobile / Partner] --> DNS[DNS]
    DNS --> EDGE[CDN / WAF]
    EDGE --> LB[Load Balancer]
    LB --> GW[API Gateway]
    GW --> S1[Account Service]
    GW --> S2[Payment Service]
    GW --> S3[Customer Service]
```

The exact products and hops vary by platform. Avoid inserting redundant layers without a clear operational or security purpose.

## 2. API Gateway vs reverse proxy vs load balancer

| Component | Primary responsibility | Typical capabilities |
|---|---|---|
| Reverse proxy | Forward requests on behalf of clients | TLS termination, routing, header manipulation, buffering |
| Load balancer | Distribute traffic across healthy targets | Health checks, algorithms, connection distribution |
| API gateway | Govern API traffic at the application/API edge | API routes, auth integration, quotas, rate limits, policies, API analytics |
| CDN | Serve/cache content close to users | Static caching, edge delivery, TLS, origin protection |
| WAF | Inspect and filter HTTP traffic | Managed/custom rules, threat signatures, request filtering |

Products can overlap. For example, a cloud load balancer may support path routing and TLS, while an API gateway may provide load distribution among integrations. Compare capabilities and operational boundaries, not just product names.

## 3. Gateway responsibilities

Common edge responsibilities:
- Route by host, path, method, headers, or version.
- Validate request shape and enforce payload limits.
- Authenticate callers or validate tokens where supported.
- Enforce coarse-grained scopes, quotas, and rate limits.
- Apply CORS policy for browser clients.
- Add or propagate correlation and trace context.
- Transform protocols or headers when justified.
- Protect backend services from malformed or abusive traffic.
- Publish API metrics and access logs with sensitive data redacted.

Responsibilities that generally belong in domain services:
- Account eligibility and balance rules.
- Payment authorization decisions.
- Ledger posting and financial invariants.
- Customer-specific business entitlements.
- Domain validation that must remain consistent across entry points.

A gateway can enforce a coarse API scope, but the service must still enforce business authorization using trusted identity and domain context.

## 4. Routing and API composition

### Routing

Use explicit route definitions, health-aware upstreams, and controlled defaults. Avoid broad catch-all routes that unintentionally expose internal endpoints.

Example:

```text
/api/v1/accounts/**  -> account-service
/api/v1/payments/**  -> payment-service
/api/v1/customers/** -> customer-service
```

### API composition

A gateway or Backend-for-Frontend (BFF) may aggregate data from multiple services to reduce client round trips. Be cautious:
- Parallelize independent calls where safe.
- Set a total deadline and per-dependency timeouts.
- Define partial-response behavior.
- Avoid turning the gateway into a large domain orchestration layer.
- Cache only data whose freshness and authorization semantics are understood.

For complex long-running business workflows, use a workflow/orchestration capability rather than hiding the process in gateway scripts.

## 5. Backend-for-Frontend (BFF)

A BFF is a client-specific backend boundary, for example:
- Web BFF for browser-specific response shapes.
- Mobile BFF for mobile network and payload constraints.
- Partner API facade for external integration contracts.

Benefits include tailored payloads, independent client evolution, and reduced client coupling to internal service topology.

Costs include additional services, duplicated composition logic, more deployment units, and potential policy drift. Create a BFF when client needs materially differ—not automatically for every client.

## 6. Authentication and authorization

A typical token-based flow:

```mermaid
sequenceDiagram
    participant U as User / Client
    participant IDP as Identity Provider
    participant G as API Gateway
    participant S as Backend Service
    U->>IDP: Authenticate / obtain access token
    IDP-->>U: Signed access token
    U->>G: HTTPS request + Bearer token
    G->>G: Validate signature, issuer, audience, expiry
    G->>S: Forward trusted identity context
    S->>S: Enforce domain authorization
    S-->>G: Response
    G-->>U: Response
```

Architectural considerations:
- Validate signature using trusted issuer keys/JWKS and an approved algorithm policy.
- Validate issuer (`iss`), audience (`aud`), expiry (`exp`), not-before (`nbf`) where applicable, and required scopes/claims.
- Handle key rotation and key-cache refresh safely.
- Do not trust identity headers supplied directly by an external client; strip or overwrite them at the edge.
- Do not log access tokens or secrets.
- Keep authorization decisions close to the resource and business rule.
- Define behavior for identity-provider or JWKS outages.

JWT is a token format, not an authentication protocol by itself. OAuth 2.0 and OpenID Connect have distinct roles; select the correct flow for the client type and threat model.

## 7. Service-to-service security and mTLS

mTLS provides mutual certificate-based authentication between two TLS peers. It is commonly appropriate for service-to-service or gateway-to-service connections where both sides can manage certificates.

A browser generally does not need a client certificate for a public consumer API. A common design is:
1. Browser authenticates with the identity provider and sends an access token over HTTPS.
2. Edge controls protect the public endpoint.
3. Gateway authenticates to the backend using mTLS or another approved workload identity mechanism.
4. Backend validates the trusted caller identity and the end-user authorization context.

mTLS does not replace user authentication or authorization. Certificate issuance, trust bundles, rotation, revocation, expiry monitoring, and workload identity must be designed.

## 8. Rate limiting, quotas, and abuse protection

Distinguish:
- **Rate limit:** maximum request rate over a time window.
- **Quota:** consumption allowance over a longer period, often per subscription or client.
- **Concurrency limit:** maximum simultaneous in-flight requests.
- **Payload limit:** maximum request or response size.

Choose keys carefully: client ID, API key, authenticated subject, tenant, or a combination. Avoid using a caller-controlled header as the only identity for a limit.

Consider distributed enforcement across gateway instances, burst behavior, fairness, trusted partner tiers, and what happens when the rate-limit store is unavailable. Return a consistent response such as HTTP 429 and, where appropriate, a `Retry-After` header.

Do not rely on the gateway alone to protect expensive backend operations. Services should also use bounded concurrency, admission control, and dependency protection.

## 9. Timeouts, retries, and circuit protection

- Establish a request deadline and allocate a budget across gateway and downstream calls.
- Do not allow each hop to independently consume the full client timeout.
- Retry only when the operation is safe to retry and the failure is plausibly transient.
- Use idempotency keys for retryable financial commands.
- Avoid retry amplification across multiple layers.
- Use circuit breakers and bulkheads where they protect dependencies; these may be implemented in services, service mesh, gateway, or client libraries depending on the architecture.
- Return a clear timeout or overload response without exposing internal stack traces.

A gateway should not blindly retry a payment POST unless the API contract and idempotency behavior make that safe.

## 10. CORS, headers, and browser concerns

CORS is a browser-enforced cross-origin policy, not an authentication mechanism. Define allowed origins, methods, and headers narrowly. Avoid wildcard origins when credentials are involved.

At the edge:
- Remove untrusted forwarding and identity headers before setting trusted values.
- Set appropriate security headers where the edge owns that policy.
- Enforce request-size limits.
- Redact authorization and sensitive query parameters from access logs.
- Ensure cache keys include relevant variation and do not leak personalized responses.

## 11. API versioning and compatibility

Prefer additive, backward-compatible evolution where possible. Versioning options include:
- URI: `/api/v1/payments`
- Header or media-type versioning
- Explicit contract version negotiated with a client

Document the selected strategy and avoid maintaining versions indefinitely. Publish deprecation timelines, measure usage, notify consumers, and test old and new contracts during migration.

Do not confuse API versioning with internal service release versions.

## 12. AWS and enterprise reference patterns

### Pattern A: Static UI and API on AWS

```mermaid
flowchart TB
    U[Browser] --> DNS[Route 53 / Enterprise DNS]
    DNS --> CF[CloudFront]
    CF -->|Static assets| S3[(Private S3 origin)]
    CF -->|/api/* origin route| WAF[AWS WAF]
    WAF --> ALB[Application Load Balancer]
    ALB --> APIGW[API Gateway integration / private API path]
    APIGW --> OCP[Services on OCP / ROSA]
    OCP --> DB[(Service-owned databases)]
```

This is one possible conceptual pattern, not a mandatory AWS topology. In a real design, confirm supported private integrations, network connectivity, DNS, WAF placement, and whether ALB and API Gateway are both needed. CloudFront can serve static assets from S3; API requests follow the configured API origin. Avoid assuming that every API request must traverse every listed component.

### Pattern B: Enterprise service access

```mermaid
flowchart LR
    Client[Internal / Partner Client] --> DNS[Enterprise DNS]
    DNS --> EDGE[WAF / Edge]
    EDGE --> LB[ALB / Ingress]
    LB --> GW[API Gateway]
    GW -->|JWT validation / policy| SVC[OCP Service]
    GW <-->|mTLS| SVC
    SVC --> VAULT[Vault: workload secrets / certificate workflow]
    SVC --> DB[(Owned data store)]
```

Vault can support secret and certificate lifecycle integrations, depending on the enterprise PKI design. Do not pass long-lived secrets through gateway configuration or embed them in application images. Prefer workload identity and short-lived credentials where supported.

### Important architecture review questions

- Does the ALB route to the API gateway, or is the gateway the public entry point?
- Where is TLS terminated, and where is TLS/mTLS re-established?
- Which component owns WAF inspection?
- Which identity validates the end-user token?
- How does the backend authenticate the gateway/workload?
- Are private integrations and network routes supported by the chosen cloud products?
- Is there a clear reason for every hop?

## 13. Resilience and high availability

- Deploy gateways across availability zones where supported.
- Configure health checks and safe upstream draining.
- Keep gateway configuration versioned and deployable through CI/CD.
- Test configuration rollout and rollback.
- Define fail-open versus fail-closed behavior for auth, quotas, and policy dependencies.
- Protect gateway control plane and data plane separately.
- Avoid a single shared gateway becoming a noisy-neighbor bottleneck.
- Load-test route matching, token validation, logging, and policy execution at expected peak rates.

## 14. Observability and API governance

Measure at minimum:
- Request rate by route/client/status.
- p50, p95, and p99 latency.
- 4xx and 5xx rates.
- Upstream connect, response, and timeout errors.
- Rate-limit rejections and quota consumption.
- Token validation failures, without logging token contents.
- Backend saturation and connection-pool pressure.
- Configuration version and rollout status.

Propagate trace context and correlation IDs. Use low-cardinality metric labels; do not put raw user IDs, account numbers, or arbitrary paths into metric labels.

Govern APIs with an inventory/catalogue, named owners, OpenAPI contracts, security classification, lifecycle state, consumer onboarding, and deprecation policy.

## 15. Common anti-patterns

- **Gateway as a monolith:** domain rules and orchestration accumulate at the edge.
- **Gateway bypass:** clients can reach backend services directly and avoid policies.
- **Too many hops:** layers are added without clear ownership or value.
- **Blind retries:** non-idempotent financial commands are retried.
- **Token trust by presence:** token signature, audience, issuer, and expiry are not validated.
- **Header spoofing:** external identity headers are trusted.
- **Overly broad CORS:** unnecessary origins and methods are allowed.
- **No API lifecycle:** versions remain forever and consumers are unknown.
- **Sensitive logging:** tokens, account data, or payment payloads appear in logs.
- **Gateway-only authorization:** services do not enforce domain-level access.
- **Unbounded aggregation:** BFF/gateway fans out to many services without deadlines or partial-failure behavior.

## 16. Architecture decision record exercise

Write an ADR for a public and partner-facing banking API edge.

Include:
- Client types and trust boundaries.
- DNS, CDN, WAF, load balancer, gateway, ingress, and service responsibilities.
- Public versus private API exposure.
- OAuth2/OIDC token validation and backend identity.
- mTLS termination and re-encryption points.
- Rate-limit and quota keys.
- Idempotency and retry policy for payment commands.
- CORS, payload limits, logging, and trace propagation.
- Availability, latency, throughput, and recovery objectives.
- Alternatives and reasons for each selected hop.

## 17. Hands-on exercises

1. Write an OpenAPI contract for `POST /api/v1/payments` and `GET /api/v1/payments/{paymentId}`.
2. Define route rules for accounts, payments, and customers.
3. Design JWT validation requirements for issuer, audience, expiry, and scopes.
4. Add a gateway-to-service mTLS trust flow to an architecture diagram.
5. Define rate limits for retail users, internal applications, and partner clients.
6. Specify safe retry behavior for payment creation using an idempotency key.
7. Define CORS policy for a browser UI hosted on a separate origin.
8. Create a dashboard specification for route-level latency, errors, and throttling.
9. Compare a design with ALB + API Gateway against a design with a single edge component. Document the reason for each hop.

## 18. Architect-level interview questions

1. What is the difference between an API gateway, reverse proxy, and load balancer?
2. When would you introduce a BFF?
3. Which responsibilities belong in the gateway and which belong in domain services?
4. How do you validate JWTs securely?
5. How do OAuth2 and OpenID Connect differ?
6. How would you implement mTLS between a gateway and OCP services?
7. Does a public browser client need mTLS? Explain the trust boundary.
8. How would you implement rate limiting across multiple gateway instances?
9. How do you prevent retries from creating duplicate payments?
10. How would you design gateway timeouts for a multi-service request?
11. What are the risks of API aggregation at the gateway?
12. How do you manage API version deprecation?
13. Where would you place WAF, CDN, ALB, and API Gateway in an AWS design?
14. How do you prevent clients from bypassing the gateway?
15. What metrics and SLOs would you define for an enterprise API edge?

## 19. Suggested interview answer

**Question: Design a secure API edge for a banking application hosted on AWS and OCP.**

“I would begin by defining public, partner, and internal trust boundaries. DNS would resolve the application endpoint to the selected edge entry point. For browser applications, CloudFront can deliver static assets from a private S3 origin, while API paths are routed to the configured API origin. WAF and load balancing would be placed according to the selected network topology, and I would include API Gateway only where its API governance and policy capabilities justify the additional hop.

The gateway would validate access tokens against the trusted issuer, audience, expiry, and required scopes, apply rate limits, enforce payload limits, and propagate correlation and trace context. Backend services on OCP would authenticate the calling workload using mTLS or an approved workload identity mechanism and would still enforce domain-level authorization. Vault and enterprise PKI integrations would support controlled secret and certificate lifecycle management.

For payment commands, I would define idempotency semantics and avoid blind retries. I would set an end-to-end deadline, protect downstream dependencies, and define safe failure behavior for authentication and quota services. Finally, I would monitor route-level p95/p99 latency, 4xx/5xx rates, upstream timeouts, throttling, token validation failures, and backend saturation, with configuration versioning and rollback through CI/CD.”

## 20. Completion criteria

- [ ] Every edge component has a clear responsibility and owner.
- [ ] Trust boundaries and public/private routes are documented.
- [ ] JWT validation and backend workload authentication are explicit.
- [ ] Domain authorization remains enforced by services.
- [ ] mTLS termination and certificate lifecycle are documented.
- [ ] Rate limits, quotas, deadlines, and retry safety are defined.
- [ ] CORS, payload limits, and sensitive logging are reviewed.
- [ ] API contracts, versioning, ownership, and deprecation are governed.
- [ ] Availability, latency, security, and operational SLOs are measurable.
- [ ] Each network hop has a documented reason.
