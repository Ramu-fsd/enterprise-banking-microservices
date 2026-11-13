# 05 – Inter-Service Communication

Architect-level guidance for choosing and designing communication between microservices. Examples use Java/Spring-based banking systems and payment workflows.

## Learning objectives

- Compare synchronous REST and gRPC with asynchronous messaging.
- Choose communication styles based on business semantics and NFRs.
- Design resilient request/response calls.
- Understand timeouts, retries, idempotency, circuit breakers, and bulkheads.
- Design API and event contracts for independent deployment.
- Handle versioning, errors, correlation, and security.
- Explain communication trade-offs in architecture interviews.

## 1. Communication choices

| Style | Typical technology | Best suited for | Main trade-off |
|---|---|---|---|
| Synchronous HTTP | REST / JSON | Resource APIs, commands and queries needing immediate response | Runtime dependency and latency coupling |
| Synchronous RPC | gRPC / Protocol Buffers | Low-latency service-to-service calls, strongly defined contracts, streaming | Requires RPC tooling and compatible clients |
| Asynchronous messaging | Kafka / message broker | Event distribution, decoupled workflows, fan-out, buffering | Eventual consistency and operational complexity |
| In-process | Method/module calls | Within one deployable boundary | Not suitable as a cross-service integration contract |

Do not choose a protocol based only on popularity. Start with the business interaction: does the caller need an immediate answer, or can the work complete asynchronously?

## 2. Synchronous communication

### REST

REST commonly uses HTTP resource-oriented endpoints and JSON payloads. It is broadly interoperable and easy to inspect.

Example:
```http
GET /api/accounts/ACC-10001
Authorization: Bearer <access-token>
X-Correlation-Id: 8b4d...
```

Example response:
```json
{
  "accountId": "ACC-10001",
  "status": "ACTIVE",
  "currency": "USD"
}
```

Use REST for:
- Resource-oriented APIs.
- Browser/mobile/client integrations.
- Commands and queries that require an immediate result.
- Public or partner APIs where broad interoperability matters.

### gRPC

gRPC uses Protocol Buffers contracts and HTTP/2. It supports unary calls and streaming patterns.

Example `.proto` contract:
```protobuf
syntax = "proto3";

package account.v1;

service AccountService {
  rpc GetAccount (GetAccountRequest) returns (GetAccountResponse);
}

message GetAccountRequest {
  string account_id = 1;
}

message GetAccountResponse {
  string account_id = 1;
  string status = 2;
  string currency = 3;
}
```

Use gRPC when:
- Service-to-service calls need compact, strongly typed contracts.
- Streaming is useful.
- The client/server environment supports generated stubs and HTTP/2.
- Internal platform standards support gRPC observability and security.

gRPC is not automatically faster in every workload. Benchmark with realistic payloads, network paths, TLS, concurrency, and client behavior.

## 3. Asynchronous communication

With asynchronous messaging, a producer publishes a message/event and does not wait for every consumer to finish processing.

```mermaid
flowchart LR
    P[Payment Service] --> K[(Kafka)]
    K --> L[Ledger Consumer]
    K --> N[Notification Consumer]
    K --> R[Risk Analytics Consumer]
```

Benefits:
- Temporal decoupling.
- Fan-out to multiple consumers.
- Buffering during bursts or downstream slowdowns.
- Independent consumer scaling.

Trade-offs:
- Eventual consistency.
- Duplicate delivery and ordering considerations.
- More complex tracing, replay, schema governance, and operations.

Use an event to communicate a business fact that has happened, such as `PaymentAccepted`. Use a command when asking a specific owner to perform an action, such as `PostLedgerEntry`. Keep event and command semantics clear.

## 4. Choosing the right style

| Requirement | Typical choice | Reason |
|---|---|---|
| Validate account status before accepting a payment | REST or gRPC | Caller needs an immediate decision |
| Notify multiple downstream systems that payment was accepted | Kafka event | Fan-out and temporal decoupling |
| Retrieve a customer-facing account resource | REST | Resource query and broad interoperability |
| Internal high-volume typed service call | gRPC or REST | Decide through measured latency, tooling, and team standards |
| Process ledger posting after durable acceptance | Kafka / messaging | Decouples posting from request path; requires clear state semantics |
| Update a dashboard projection | Kafka event consumer | Asynchronous read-model update |

Avoid using asynchronous messaging merely to hide a synchronous business dependency. If the caller must know the result before continuing, model the request/response decision explicitly.

## 5. Synchronous call-chain risks

Suppose an API request traverses:
`API Gateway → Payment → Account → Risk → Limit`.

If every hop waits for the next, end-to-end latency and failure probability increase. A slow dependency can consume request threads and connection pools.

Design controls:
- Set an end-to-end latency budget.
- Allocate smaller per-hop timeout budgets.
- Use connection pooling with bounded limits.
- Limit fan-out and parallel calls.
- Apply bulkheads to isolate dependency pools.
- Use circuit breakers for repeated failures.
- Avoid retry storms.
- Define which failures are fail-open or fail-closed with business/security approval.

## 6. Timeout design

A timeout bounds how long a caller waits. It is not the same as cancelling work on the server.

Example budget (illustrative only):
- API gateway total request budget: 1,000 ms.
- Payment service internal processing budget: 800 ms.
- Account lookup budget: 200 ms.
- Risk decision budget: 300 ms.
- Remaining time reserved for local processing and response.

These numbers must be derived from actual SLOs and measured latency distributions. Do not configure each downstream timeout to exceed the remaining caller budget.

Important:
- Set connect, response/read, and overall deadlines as appropriate.
- Propagate deadlines where the protocol supports it.
- Ensure downstream work can stop or safely complete after caller timeout.
- Treat a timeout as an unknown outcome: the server may have committed the operation even if the response was lost.

## 7. Retry design

Retries can improve resilience for transient failures, but they can amplify load and duplicate side effects.

Good practices:
- Retry only transient, explicitly classified failures.
- Use bounded attempts and exponential backoff.
- Add jitter to avoid synchronized retry bursts.
- Respect the overall request deadline.
- Do not retry validation, authorization, or permanent business failures.
- Ensure non-idempotent operations use idempotency keys or deduplication.
- Prefer asynchronous retry/DLT for message-processing workflows.

Example backoff with jitter (conceptual):
```text
delay = random(0, min(maxDelay, baseDelay * 2^attempt))
```

Do not blindly retry a payment initiation after a timeout. The first request may have succeeded. Query by idempotency key or use a stable business request identifier.

## 8. Idempotency

An operation is idempotent when repeating it with the same identity does not create additional business effects.

For a payment API:
- Client supplies an `Idempotency-Key`.
- Service stores the key, request hash, processing state, and response/reference.
- A repeated request with the same key and same payload returns the original result or current status.
- Reusing the same key with a different payload is rejected.
- Retention duration and key scope are explicit.

For Kafka consumers:
- Use stable event IDs.
- Store inbox markers and business effects in one local transaction.
- Enforce uniqueness in the database.
- Handle concurrent duplicate races.

## 9. Circuit breaker

A circuit breaker prevents repeated calls to a dependency that is likely unhealthy.

States:
- **Closed:** calls flow; failures are measured.
- **Open:** calls fail fast or use an approved fallback.
- **Half-open:** a limited number of trial calls determine recovery.

Circuit breakers do not replace timeouts. They complement timeouts and bounded retries.

Use fallback only when the business semantics permit it. For example, a non-critical recommendation lookup may degrade gracefully; a payment authorization or sanctions check may need to fail closed.

## 10. Bulkhead isolation

Bulkheads isolate resources so one slow dependency cannot exhaust all service capacity.

Examples:
- Separate thread/connection pools for Account and Risk calls.
- Per-dependency concurrency limits.
- Separate consumer groups and worker pools for unrelated workloads.
- Resource quotas for CPU and memory.

A bulkhead should have an explicit capacity and saturation policy. Monitor queue depth, active threads, rejected calls, and connection-pool utilization.

## 11. API contract design

A stable API contract should define:
- Resource/operation semantics.
- Request and response schemas.
- Validation rules and limits.
- Authentication and authorization.
- Error model and status codes.
- Idempotency behavior.
- Pagination, filtering, and sorting.
- Timeout and rate-limit expectations.
- Compatibility and deprecation policy.

### Example error response

```json
{
  "type": "https://api.example.com/problems/account-inactive",
  "title": "Account is inactive",
  "status": 422,
  "code": "ACCOUNT_INACTIVE",
  "correlationId": "8b4d..."
}
```

Do not expose stack traces, database details, internal hostnames, or sensitive data in client-facing errors.

## 12. Versioning and compatibility

Prefer additive, backward-compatible changes:
- Add optional fields with safe defaults.
- Avoid renaming/removing fields without a migration plan.
- Define unknown-field behavior.
- Keep old and new versions interoperable during rolling deployments.
- Use consumer-driven contract tests where useful.
- Publish deprecation timelines and monitor actual usage.

For events, use schema governance and compatibility checks. Do not assume JSON means schema-free.

## 13. Correlation and distributed tracing

Propagate:
- Trace context (`traceparent` where supported).
- Correlation/request ID.
- Business identifiers such as `paymentId` (avoid sensitive identifiers).
- Authenticated service identity context.

Use logs, metrics, and traces together. A correlation ID is useful for log search, while distributed trace context captures causal spans across services. Do not place secrets or sensitive customer data in trace baggage.

## 14. Security for service communication

- Authenticate callers and authorize operations.
- Use OAuth2/OIDC access tokens where appropriate.
- Use mTLS for workload identity and transport protection where platform standards require it.
- Apply least-privilege service identities and network policies.
- Rotate certificates and secrets.
- Validate token issuer, audience, expiry, and scopes/claims.
- Avoid blindly forwarding end-user tokens to every downstream service.
- Protect broker topics with ACLs and encrypt traffic.
- Redact sensitive fields from logs and telemetry.

## 15. Banking scenario: payment authorization

Illustrative design:
1. Client calls Payment API with an idempotency key.
2. Payment authenticates/authorizes the request and validates basic fields.
3. Payment calls Account synchronously for an eligibility decision because the result is required before acceptance.
4. Payment calls Risk synchronously if the risk decision is required inline; timeout/fail-open/fail-closed policy must be agreed with risk and compliance owners.
5. Payment persists its state and outbox event in one database transaction.
6. Downstream Ledger and Notification consumers process events asynchronously.
7. The client receives an accepted/pending response and queries status or receives a status update.

Distinguish payment acceptance from ledger posting and settlement. Do not imply that an HTTP 202 response means funds have settled.

## 16. Common mistakes

1. Using Kafka for every interaction, even when an immediate answer is required.
2. Building long synchronous call chains.
3. Setting no timeouts or setting timeouts independently without an end-to-end budget.
4. Retrying non-idempotent payment operations.
5. Applying circuit breakers without business-aware fallback rules.
6. Sharing internal database entities as API contracts.
7. Breaking changes during rolling deployments.
8. Propagating end-user tokens without audience/scope review.
9. Logging access tokens or sensitive payment data.
10. Treating correlation IDs as a substitute for distributed tracing.

## 17. Architecture review checklist

- Does the caller need an immediate decision?
- Is REST, gRPC, or messaging the right semantic fit?
- What is the end-to-end latency budget?
- Are connect/read/overall timeouts configured?
- Which failures are retryable and how many attempts?
- Is the operation idempotent?
- What happens when a dependency is unavailable?
- Are circuit breaker and bulkhead policies appropriate?
- Are API/event contracts backward compatible?
- Are trace and correlation context propagated?
- Are service identity and authorization enforced?
- Are failure modes tested under load?

## 18. Interview questions

1. REST vs gRPC vs Kafka: when do you choose each?
2. What is the difference between a command and an event?
3. How do you avoid cascading failures in synchronous calls?
4. Why is a timeout an unknown outcome for a payment request?
5. How do retries cause duplicate transactions?
6. Explain circuit breaker states.
7. What is bulkhead isolation?
8. How do you design API idempotency?
9. How do you evolve REST and Kafka contracts without breaking consumers?
10. How do you trace a request across REST and Kafka boundaries?

### Model answer: REST or Kafka for Payment-to-Ledger?

I would first clarify the business contract. If Payment must synchronously know that Ledger has completed a posting before it can respond, a request/response interaction may be needed, with strict timeout and failure semantics. If payment acceptance can be committed first and ledger posting can complete asynchronously, I would publish a durable payment event using an outbox and let Ledger consume it idempotently. The API would expose a pending/accepted state until the posting outcome is known. The choice depends on accounting rules, customer experience, consistency, and recovery requirements—not simply throughput.

## 19. Hands-on exercises

1. Design a REST API contract for `POST /payments` including idempotency and error semantics.
2. Define a gRPC contract for an internal Account eligibility query.
3. Mark each interaction in a payment workflow as sync or async and justify it.
4. Allocate an end-to-end latency budget across Gateway, Payment, Account, and Risk.
5. Define retryable vs non-retryable errors for a payment command.
6. Design a circuit breaker policy for a non-critical customer-profile dependency.
7. Design a bulkhead for Account and Risk calls.
8. Define an event contract for `PaymentAccepted` and its compatibility policy.
9. Draw trace propagation across REST and Kafka.
10. Create failure scenarios for timeout-after-commit, duplicate request, broker outage, and slow downstream service.

## Completion criteria

You should be able to choose communication styles based on business semantics, design resilient synchronous calls, define safe retry/idempotency rules, evolve contracts compatibly, and explain failure behavior end to end.

## Next section

`06-event-driven-architecture/` – event-driven design, event notification vs event-carried state transfer, pub/sub, event choreography, event contracts, and event governance.
