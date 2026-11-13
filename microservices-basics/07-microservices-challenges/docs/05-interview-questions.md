# Interview questions — microservices challenges

## 1. What is a partial failure?
A subset of components fails while others remain operational. The caller must handle dependency failure without assuming the entire system is uniformly up or down.

## 2. Why are timeouts mandatory?
Without deadlines, calls can occupy threads and connections indefinitely. Timeouts bound resource consumption and latency, though the caller must still handle an unknown remote outcome.

## 3. Why can retries make an outage worse?
Retries increase traffic to an already overloaded dependency. Use bounded retries, backoff, jitter, retry budgets and idempotency.

## 4. Explain a cascading failure.
A slow dependency consumes upstream resources, causing queues and timeouts across callers. Circuit breakers, bulkheads, deadlines and load shedding help contain it.

## 5. How do you manage cross-service transactions?
Use local transactions and a workflow pattern such as Saga, plus outbox, idempotency and reconciliation as appropriate. Do not stretch a database transaction across network calls.

## 6. How do you debug a request spanning six services?
Propagate trace context and correlation IDs, inspect distributed traces, structured logs and service-level metrics, then identify the slow or failing span.

## 7. What is graceful degradation?
Providing a reduced but safe capability when a dependency is unavailable. It must respect business and regulatory constraints; never silently bypass mandatory payment or risk controls.

## 8. What makes microservices operationally expensive?
More deployments, networks, data stores, contracts, monitoring, security boundaries, incident paths and compatibility concerns.
