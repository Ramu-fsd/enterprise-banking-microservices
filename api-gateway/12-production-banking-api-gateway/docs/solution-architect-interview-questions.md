# Solution Architect Interview Questions and Answer Frameworks

## 1. Why do you need an API Gateway if ALB and OpenShift Route already exist?

**Answer framework:** ALB and OpenShift Route primarily provide ingress distribution and exposure. A gateway provides API-aware policies such as route mapping, token validation, quotas, header normalization, and bounded resilience. Avoid duplicating TLS, WAF, or routing responsibilities across layers. Explain the responsibility boundary and operational cost.

## 2. Where should authorization happen?

**Answer framework:** The gateway validates token authenticity and coarse scopes. The domain service enforces resource-level authorization and business entitlements because it owns the data and business context. Never trust caller-supplied identity headers.

## 3. How do you secure browser-to-service traffic with mTLS?

**Answer framework:** Browser-to-edge uses HTTPS and OAuth/OIDC. Internal gateway-to-service communication uses workload mTLS with certificates from internal PKI. Do not distribute internal client certificates to browsers.

## 4. How would you design payment retries?

**Answer framework:** Gateway retries are disabled for non-idempotent payment writes by default. The client supplies an idempotency key; Payment Service persists the key, request hash, and result in the same transaction as the payment/outbox. A repeated key with the same request returns the original result; a conflicting payload is rejected. The client queries payment status after ambiguous timeouts.

## 5. What happens when Redis is down?

**Answer framework:** Define route-specific fail-open/fail-closed policy. A non-critical read quota may temporarily use local conservative protection if approved; sensitive payment/authentication routes should not silently lose abuse controls. Keep Redis out of the financial source-of-truth path and alert on limiter degradation.

## 6. How do you size gateway pods?

**Answer framework:** Load-test sustainable RPS per pod at target p95/p99, measure CPU, heap, GC, active connections, TLS, Redis and downstream pools. Calculate baseline replicas, then add tested failure headroom for one pod/AZ loss. Validate HPA behavior under burst and scale-down.

## 7. How do you handle IdP outage?

**Answer framework:** Cache signing keys according to a bounded policy and monitor refresh. Continue validation only while cached keys remain trusted and within policy; fail closed if a token cannot be safely validated. Do not accept unsigned or unverifiable tokens.

## 8. How do you ensure reliable Kafka publication?

**Answer framework:** Commit the domain state and outbox row in one database transaction. A relay publishes committed rows and marks them sent after broker acknowledgement. Expect at-least-once delivery and make consumers idempotent.

## 9. How do you avoid a gateway becoming a bottleneck?

**Answer framework:** Keep it stateless, horizontally scalable, and policy-focused. Avoid business orchestration and chatty fan-out. Bound queues and connection pools, measure tail latency, and load-test failure scenarios.

## 10. How would you migrate from a monolith to gateway-based microservices?

**Answer framework:** Use a strangler approach: publish stable API contracts, route selected resources to new services, preserve legacy routes temporarily, instrument both paths, compare behavior, and migrate consumers gradually. Keep rollback and data ownership explicit.

## 11. What are your top production dashboards?

**Answer framework:** Request rate, p50/p95/p99 latency, 4xx/5xx by route/client, active/pending connections, pod CPU/memory/restarts, HPA replica count, Redis latency/errors, JWKS refresh failures, downstream timeout/circuit state, and trace exemplars.

## 12. What would you not put in the gateway?

**Answer framework:** Ledger logic, payment state transitions, customer/account ownership decisions, complex orchestration, durable business queues, and source-of-truth data. Those belong to domain services and data platforms.
