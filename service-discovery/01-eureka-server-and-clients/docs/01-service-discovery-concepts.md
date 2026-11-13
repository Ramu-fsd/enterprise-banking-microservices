# Service discovery concepts

A service registry stores the network locations of service instances. A service-discovery client can resolve a logical service name to one or more registered instances.

## Client-side discovery

1. Service instances register with a registry.
2. A caller obtains the available instances for a logical service name.
3. A client-side load balancer selects an instance.
4. The caller sends the request to that instance.

## Why it matters

- Instance addresses can change as services scale or restart.
- Callers avoid hard-coding every host and port.
- Multiple instances can be selected by a load-balancing policy.
- Registration and health status need monitoring.

## Eureka vocabulary

- Application: logical service name, such as `CUSTOMER-SERVICE`.
- Instance: one running process of that application.
- Registry: the server holding instance registration information.
- Lease renewal: periodic heartbeat from a client.
- Fetch registry: client refreshes its local view of available instances.
