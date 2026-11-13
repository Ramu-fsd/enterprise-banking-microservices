# Eureka architecture

```mermaid
flowchart TB
    E[Eureka Server :8761]
    C1[Customer Service instance :8081] -->|register / renew| E
    P1[Payment Service :8082] -->|register / renew| E
    P1 -->|resolve CUSTOMER-SERVICE| E
    P1 -->|HTTP through LoadBalancer| C1
```

The example uses one local Eureka Server. In production, registry topology, zones, security, network partitions, health behavior and platform-native discovery must be evaluated.
