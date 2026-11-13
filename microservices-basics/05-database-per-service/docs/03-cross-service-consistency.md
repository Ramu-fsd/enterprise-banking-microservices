# Cross-service data access and consistency

## Synchronous query

Payment Service can call Account Service to validate account status before accepting a payment. This provides a current response but adds latency and runtime dependency.

## Asynchronous replication

Account Service can publish account lifecycle events. Payment Service or another consumer can maintain a local read model. This reduces synchronous calls for queries but introduces eventual consistency, duplicate handling, schema evolution and reconciliation requirements.

## Distributed transaction warning

A Payment Service database transaction cannot atomically include an Account Service database transaction through ordinary local `@Transactional` usage. Use explicit workflow design such as Saga, Outbox, idempotency and compensating actions where the business process requires them.

## Sample behavior

The sample validates an account over HTTP and then inserts a payment locally. If the remote call succeeds but the local insert fails, no payment row is committed. The remote validation itself is read-only, so no cross-service compensation is needed in this narrow example.
