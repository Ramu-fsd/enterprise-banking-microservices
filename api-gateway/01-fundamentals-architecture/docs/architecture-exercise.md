# Architecture Exercise — Banking API Gateway

## Scenario
A bank exposes account inquiry, customer profile and payment APIs to mobile, web and approved partner clients. Backend services run on OpenShift on AWS.

## Deliverables
1. Context and deployment architecture.
2. Account inquiry sequence diagram.
3. Payment initiation sequence diagram.
4. Route and policy matrix.
5. NFRs: availability, p95/p99 latency, throughput, security, scalability and recoverability.
6. Failure-mode analysis for gateway, identity provider, Redis and downstream services.

## Design prompts
- Where does DNS resolve and where does WAF inspect?
- Which layer terminates public TLS?
- Where is JWT validated and where is account ownership checked?
- How are trusted headers sanitized?
- How do gateway replicas share rate-limit state?
- How are gateway configuration changes tested and rolled back?
- What happens during an identity-provider outage?
- How are payment retries made safe?

## Suggested architecture review rubric
- Clear separation of edge and domain responsibilities.
- Explicit trust boundaries.
- No reliance on gateway-only business authorization.
- Safe retry and idempotency design.
- High availability without a single point of failure.
- Observable, testable and reversible configuration changes.
