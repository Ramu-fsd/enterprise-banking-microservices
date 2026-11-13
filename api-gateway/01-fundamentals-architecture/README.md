# 01 — API Gateway Fundamentals and Architecture

## Goal

Understand why an API Gateway exists, what belongs at the edge, and how a request flows from a client to a banking microservice.

## Learning outcomes

- Explain north-south versus east-west traffic.
- Distinguish API Gateway, load balancer, ingress controller and service mesh.
- Identify cross-cutting gateway responsibilities.
- Design a gateway boundary for a banking application.
- Explain gateway failure modes and high-availability requirements.

## Core responsibilities

1. Routing to the correct upstream service.
2. TLS termination or TLS pass-through according to the security architecture.
3. Authentication token validation and propagation of trusted identity context.
4. Rate limiting and quota enforcement.
5. Request/response transformation only when justified.
6. Correlation IDs, access logs, metrics and tracing.
7. Timeouts, bounded retries and circuit-breaker policies.
8. API versioning and controlled deprecation.

A gateway should not become a second business-logic layer. Account eligibility, balance validation, payment authorization and ledger updates belong in domain services.

## Banking reference flow

```text
Mobile / Web / Partner Client
            |
            | HTTPS
            v
       DNS / WAF
            |
            v
    Load Balancer / Ingress
            |
            v
       API Gateway
       |   |   |
       |   |   +--> Rate limit / quota
       |   +------> JWT / OAuth2 validation
       +----------> Route + correlation + policy
            |
       +----+-------------------+
       |            |           |
       v            v           v
 Account Service  Payment    Customer
 (OpenShift)      Service    Service
       |            |           |
       +------------+-----------+
                    |
              Data / Events
```

## Example request lifecycle

1. A client calls `GET /api/accounts/1001`.
2. DNS resolves the public API hostname; WAF and load balancer apply edge controls.
3. The gateway validates the access token and required scope.
4. A route predicate matches `/api/accounts/**`.
5. A gateway filter adds or forwards a correlation ID and applies timeout/rate-limit policy.
6. The request is routed to Account Service.
7. Account Service performs authorization and business logic, then accesses its authoritative data store.
8. The response returns through the gateway, which records metrics and access metadata.

## Component boundaries

| Component | Primary responsibility | Not a substitute for |
|---|---|---|
| DNS | Name resolution | Traffic authorization |
| WAF | HTTP threat filtering | Business authorization |
| Load balancer | Distribute network traffic | API route policy |
| API Gateway | API edge routing and cross-cutting policies | Domain service |
| Service mesh | Service-to-service traffic policy | Public API management |
| Microservice | Domain behavior and data ownership | Gateway routing |

## Design decisions to explain in interviews

- Why put JWT validation at the gateway, and why still authorize inside the service?
- When should TLS terminate at the load balancer versus gateway?
- Which headers can be trusted, removed or regenerated?
- Which requests are safe to retry? Never blindly retry non-idempotent payment operations.
- How do you avoid a gateway becoming a single point of failure?
- How do you prevent a gateway outage from taking down every API?
- What should happen when Redis rate-limit storage is unavailable?
- How do you protect downstream services from slow clients and traffic spikes?

## Practical exercise

Design an API Gateway for a banking platform with:
- Account inquiry APIs.
- Payment initiation APIs.
- Customer profile APIs.
- JWT issued by an enterprise identity provider.
- Rate limiting by client/application.
- Services deployed on OpenShift on AWS.
- Centralized logs, metrics and distributed tracing.

Deliver:
1. A context diagram.
2. A request sequence diagram for account inquiry.
3. A request sequence diagram for payment initiation.
4. A table of gateway policies per API.
5. A failure-mode table covering gateway, identity provider, Redis and downstream service outages.

## Interview questions

1. What is an API Gateway and why is it used in microservices?
2. API Gateway vs ALB vs Kubernetes Ingress?
3. API Gateway vs service mesh?
4. Should business authorization happen only at the gateway?
5. What is the difference between route predicates and filters?
6. How would you implement rate limiting across multiple gateway replicas?
7. How should retries be handled for payment APIs?
8. How do you propagate correlation IDs and trace context?
9. How do you deploy the gateway with high availability?
10. What metrics and alerts would you define?

## Completion checklist

- [ ] Explain every component in the reference flow.
- [ ] Draw the architecture without referring to notes.
- [ ] Explain edge security versus service-level authorization.
- [ ] Identify safe and unsafe retry scenarios.
- [ ] Define gateway availability, latency and saturation metrics.
