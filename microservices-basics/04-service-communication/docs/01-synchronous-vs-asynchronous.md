# Synchronous vs asynchronous communication

## Synchronous request-response

The caller sends a request and waits for the downstream response before completing its own operation.

Examples:
- REST over HTTP.
- gRPC request-response.

Advantages:
- Straightforward request-response semantics.
- Immediate response or error from the downstream call.
- Useful when the caller needs the result before continuing.

Trade-offs:
- Adds network latency to the request path.
- Caller availability is coupled to downstream availability.
- Timeouts, connection pools, concurrency limits and failure handling are essential.
- Long chains of synchronous calls can amplify latency and failure.

## Asynchronous messaging

A producer publishes a message/event to a broker and does not need to wait for each consumer to finish processing. Consumers process independently.

Examples:
- Kafka event streams.
- Message queues.

Advantages:
- Temporal decoupling between producer and consumer.
- Consumers can scale independently.
- Useful for notifications, audit feeds, analytics and event-driven workflows.

Trade-offs:
- Eventual consistency and delayed processing.
- Duplicate delivery and replay must be handled safely.
- Ordering is scoped by broker semantics, such as Kafka partition ordering.
- Requires schema evolution, dead-letter/retry strategy, monitoring and operational ownership.

## Decision guide

Use synchronous communication when the caller needs an immediate answer to continue. Use asynchronous messaging when the business workflow can continue independently and consumers can react later. Many systems use both.
