# When to use synchronous and asynchronous communication

## Synchronous REST

Choose request-response when the caller needs an immediate result to continue, such as retrieving an account status or validating a request before responding.

Benefits:
- Direct response and straightforward control flow.
- Easy fit for queries and immediate validation.
- HTTP tooling and API contracts are widely understood.

Costs:
- Caller waits for downstream latency.
- Runtime availability is coupled across the call.
- Timeouts, connection pools, concurrency limits and resilience controls are essential.

## Asynchronous events

Choose event-driven communication when a producer publishes a fact and one or more consumers can process it independently, such as sending notifications, audit processing or analytics.

Benefits:
- Temporal decoupling.
- Multiple independent consumers.
- Buffering and replay capabilities depending on broker and retention configuration.

Costs:
- Eventual consistency and processing delay.
- Duplicate delivery and replay must be handled.
- Schema evolution, consumer lag, retries and dead-letter handling need design.

## Practical banking example

A payment API may synchronously validate a required account condition and return an acceptance response. After the payment state is committed, it may publish `PaymentAccepted` for notification, audit and reporting consumers. The notification consumer should not be required to finish before the payment API returns.

The exact split depends on business semantics. Do not publish a success event before the business operation is durably accepted.
