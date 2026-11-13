# Service discovery is not resilience

Service discovery answers: "Where can I find an instance of this service?"
Resilience answers: "What should my application do when that instance is slow, overloaded, unreachable or returning errors?"

A registry may contain an instance that becomes unhealthy immediately after registration. A client may also hold a cached instance list. Combine discovery with timeouts, health signals, load balancing, observability and explicit failure policies.
