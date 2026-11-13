# Customer Profile Cache Design — Exercise Template

## 1. Requirements

- Functional requirements:
- Expected read/write ratio:
- Peak requests per second:
- Maximum acceptable staleness:
- Availability target:

## 2. Redis key and value design

- Key:
- Data structure:
- Example value:
- TTL:

## 3. Read path

Describe cache hit and cache miss behavior.

## 4. Update and invalidation path

Explain database commit order, cache invalidation, and how missed invalidation events are recovered.

## 5. Redis outage behavior

Choose fail-open or fail-closed for this specific API and justify the decision.

## 6. Database protection

Discuss request coalescing, rate limits, circuit breakers, bounded retries, and cold-cache load.

## 7. Observability

List metrics, logs, traces, dashboards, and alerts.

## 8. Architecture diagram

Add a Mermaid sequence diagram or component diagram.

## 9. Trade-offs and open questions

Document consistency, durability, cost, and operational trade-offs.
