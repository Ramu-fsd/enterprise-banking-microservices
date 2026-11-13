# gRPC overview

gRPC is a high-performance remote procedure call framework commonly using HTTP/2 and Protocol Buffers.

## Where it can fit

- Internal service-to-service calls with strongly defined contracts.
- Streaming use cases.
- Environments where generated client/server stubs and compact binary messages are useful.

## Trade-offs

- Requires `.proto` contract management and code generation.
- Browser and external-client integration may need gRPC-Web or a gateway.
- Operational tooling and debugging differ from ordinary JSON REST.
- It does not remove network failure, timeout, security or compatibility concerns.

REST, gRPC and messaging are not mutually exclusive. Select per interaction and organizational standards.
