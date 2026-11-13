# 12 — Production Banking API Gateway Architecture

Architect-level reference design for a secure, highly available API edge in a banking / fintech platform.

## Scope

This section consolidates the preceding API Gateway topics into a production-oriented high-level design. It is a **design reference**, not a deployable application. Adapt network boundaries, identity-provider claims, service names, compliance controls, and operational thresholds to the target organization.

## Reference technology baseline

- Java 21, Spring Boot 3.x, Spring Cloud Gateway
- OpenShift on AWS (ROSA) for gateway and domain services
- Enterprise DNS (for example, Infoblox) and AWS edge/network services where applicable
- PingFederate or another enterprise OIDC/OAuth2 identity provider
- Internal PKI and mTLS for service-to-service trust
- HashiCorp Vault for secrets and certificate lifecycle integration
- Redis for distributed rate-limit state (not financial system of record)
- Kafka plus transactional outbox for asynchronous domain events
- Splunk, Prometheus, Grafana, and distributed tracing for operations

## Documents

| Area | File |
|---|---|
| End-to-end HLD | `diagrams/production-banking-api-gateway.md` |
| Request flows | `diagrams/request-flows.md` |
| NFRs and SLOs | `docs/nfr-slo-capacity-matrix.md` |
| Security | `docs/security-threat-model.md` |
| API governance | `docs/api-governance-versioning.md` |
| Capacity | `docs/capacity-planning-template.md` |
| Failure analysis | `docs/failure-mode-matrix.md` |
| Design decisions | `adrs/` |
| Operations | `runbooks/production-operations-runbook.md` |
| Interview preparation | `docs/solution-architect-interview-questions.md` |

## Architecture principles

1. The gateway is an edge policy enforcement and routing layer; business authorization remains in domain services.
2. The database and ledger remain authoritative. Redis is an optimization and coordination component only.
3. Payment writes are not blindly retried. Use idempotency keys and domain-level duplicate protection.
4. Authenticate at the edge, propagate verifiable identity context, and re-authorize sensitive actions in services.
5. Use mTLS for trusted service-to-service hops. A public browser does not receive an internal client certificate.
6. Prefer Kubernetes Service DNS on ROSA unless there is a concrete reason to operate a separate service registry.
7. Use transactional outbox for reliable publication of committed domain events.
8. Design for partial failure, bounded queues, explicit timeouts, and graceful degradation.
9. Never log access tokens, secrets, full payment credentials, or unnecessary personal data.
10. Treat API contracts, versioning, and deprecation as governed products.

## Suggested review sequence

1. Read the HLD diagram and request flows.
2. Review NFR/SLO targets and capacity assumptions.
3. Walk through the threat model and ADRs.
4. Run the operational failure scenarios as a tabletop exercise.
5. Use the interview questions to explain trade-offs and defend decisions.

## Important assumptions

- Exact TPS, latency, availability, RTO, and RPO values are workload-specific. The matrix contains example targets to validate, not universal banking standards.
- WAF, ALB, OpenShift Route/Ingress, API Gateway, and service mesh have overlapping capabilities; do not deploy every layer by default. Select each layer for a clearly owned responsibility.
- The diagram shows a representative deployment. Network connectivity between AWS, enterprise networks, and ROSA must be validated with the platform/network teams.
