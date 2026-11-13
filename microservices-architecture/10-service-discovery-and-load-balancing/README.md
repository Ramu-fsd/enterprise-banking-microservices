# 10 - Service Discovery and Load Balancing

## 1. Purpose

Microservices instances are dynamic: replicas scale up and down, pods restart, IP addresses change, and workloads move between nodes. A caller should not need a hard-coded address for every instance.

**Service discovery** answers: "Where are the healthy instances of this service?"
**Load balancing** answers: "Which eligible instance should receive this request?"

These concerns are related but distinct. Discovery supplies or maintains the set of destinations; load balancing selects among them.

## 2. Common service discovery models

### Client-side discovery

The client queries a registry or discovery endpoint, receives available instances, and chooses one.

```mermaid
flowchart LR
    C[Service Client] --> R[Service Registry]
    R -->|Instance list| C
    C -->|Select instance| S1[Service Instance A]
    C -.->|Other eligible instances| S2[Service Instance B]
```

Advantages:
- Client controls selection and can use application-aware policies.
- No separate proxy is required for every request.

Trade-offs:
- Discovery and load-balancing logic is distributed across clients.
- Every client technology needs compatible discovery behavior.
- Client-side caches must handle stale endpoints and registry changes.

### Server-side discovery

The client calls a stable endpoint. A load balancer or proxy resolves/selects a healthy backend.

```mermaid
flowchart LR
    C[Service Client] --> V[Virtual Service / Proxy]
    V --> S1[Service Instance A]
    V --> S2[Service Instance B]
    V --> S3[Service Instance C]
```

Advantages:
- Clients use a stable endpoint.
- Routing policy and health selection can be centralized.

Trade-offs:
- The proxy/load-balancer tier must be highly available and scalable.
- Additional network hops and operational components may be introduced.

## 3. Service registry and registration

A registry maintains service instance metadata such as:
- Logical service name.
- Network address and port.
- Availability zone, region, cluster, or namespace.
- Health/readiness state.
- Version or deployment metadata.
- Optional routing labels and capabilities.

Registration approaches:
- **Self-registration:** an instance registers and deregisters itself.
- **Third-party registration:** a platform controller or agent registers instances on their behalf.
- **Platform-native discovery:** the orchestration platform maintains service endpoints.

In Kubernetes and OpenShift, the platform normally provides service naming and endpoint management. Applications generally should not implement a separate registry unless there is a specific cross-platform or non-cluster requirement.

## 4. DNS-based discovery

A service name can resolve to a stable virtual IP or a set of endpoint addresses. DNS provides naming and resolution, but caching and TTL behavior matter.

Consider:
- DNS TTL and client-side DNS caching.
- Resolver behavior in JVMs and containers.
- What happens when an endpoint changes.
- Whether DNS returns one virtual IP or multiple addresses.
- How health is reflected in the returned records.
- Connection pools that continue using an old resolved address.

DNS-based discovery is not always instantaneous. A low TTL does not guarantee every client refreshes at that exact interval.

## 5. Kubernetes and OpenShift service discovery

A Kubernetes `Service` provides a stable name and virtual IP for a set of selected pods. The platform maintains endpoint information as pods become eligible or ineligible.

```mermaid
flowchart TB
    C[Calling Pod] --> DNS[Cluster DNS]
    DNS -->|orders-service.namespace.svc| VIP[Service ClusterIP]
    VIP --> EP[Service Endpoint Selection]
    EP --> P1[Orders Pod 1]
    EP --> P2[Orders Pod 2]
    EP --> P3[Orders Pod 3]
```

Example service definition:

```yaml
apiVersion: v1
kind: Service
metadata:
  name: orders-service
  namespace: banking
spec:
  selector:
    app: orders
  ports:
    - name: http
      port: 8080
      targetPort: 8080
  type: ClusterIP
```

Call the service by its DNS name from another pod:

```text
http://orders-service.banking.svc.cluster.local:8080
```

Within the same namespace, the shorter name may be sufficient:

```text
http://orders-service:8080
```

OpenShift uses Kubernetes service and endpoint concepts. The exact DNS suffix and cluster configuration should be confirmed for the target cluster.

### Service vs Route vs Ingress

- **Service:** stable in-cluster endpoint for a set of pods.
- **Ingress:** Kubernetes API abstraction for HTTP(S) routing, implemented by an ingress controller.
- **OpenShift Route:** OpenShift resource that exposes a service through the router.
- **LoadBalancer Service:** requests an external load balancer from a supported infrastructure provider.

Do not use a public Route/Ingress to communicate between services when an internal Service endpoint is sufficient.

## 6. Health checks and pod readiness

Different health signals answer different questions:

- **Startup probe:** has the application completed startup?
- **Liveness probe:** is the process stuck or unhealthy enough to require restart?
- **Readiness probe:** should this instance receive traffic now?

Readiness is especially important for traffic eligibility. A pod can be running but not ready because it is warming caches, applying migrations, or waiting for a critical local dependency.

Example probe configuration:

```yaml
startupProbe:
  httpGet:
    path: /actuator/health
    port: 8080
  failureThreshold: 30
  periodSeconds: 10

readinessProbe:
  httpGet:
    path: /actuator/health/readiness
    port: 8080
  periodSeconds: 5
  timeoutSeconds: 2

livenessProbe:
  httpGet:
    path: /actuator/health/liveness
    port: 8080
  periodSeconds: 10
  timeoutSeconds: 2
```

Tune thresholds to actual startup and recovery behavior. A liveness probe that fails whenever a downstream database is temporarily unavailable can restart every replica and amplify an outage. Keep liveness focused on whether the process itself can make progress; use readiness for traffic eligibility.

## 7. Load-balancing algorithms

| Algorithm | Selection behavior | Useful when |
|---|---|---|
| Round robin | Rotates across eligible targets | Similar instance capacity and request cost |
| Weighted round robin | Sends traffic according to configured weights | Different instance sizes or gradual rollout |
| Least connections | Selects target with fewer active connections | Connection duration varies |
| Least outstanding requests | Selects target with fewer in-flight requests | Request concurrency is a useful load signal |
| Random / power of two choices | Random selection, optionally comparing two targets | Simple scalable selection |
| Consistent hashing | Maps a key to a stable target where possible | Affinity or cache locality is needed |
| Client-side adaptive | Uses observed latency/load signals | Client library has reliable telemetry and policy |

No algorithm is universally best. A round-robin policy can perform poorly when request durations vary widely; least-connections can be misleading when connections are pooled or multiplexed.

## 8. Layer 4 vs Layer 7 load balancing

- **Layer 4:** distributes TCP/UDP flows using network-level information. It generally does not need to understand HTTP paths or headers.
- **Layer 7:** understands application protocols such as HTTP and can route using host, path, method, or headers.

Examples:
- AWS Network Load Balancer (NLB) is primarily a Layer 4 load balancer.
- AWS Application Load Balancer (ALB) is a Layer 7 HTTP/HTTPS load balancer.
- An API gateway can add API-specific policies beyond basic request distribution.

Choose based on protocol, routing needs, TLS design, performance, and operational ownership.

## 9. AWS load-balancing patterns

### ALB

Common capabilities:
- HTTP/HTTPS routing.
- Host-based and path-based routing.
- Target groups and health checks.
- Integration with supported AWS compute targets.
- TLS termination and certificate integration.

### NLB

Common capabilities:
- TCP, TLS, and UDP use cases depending on configuration.
- High-performance network-level load balancing.
- Static IP address support and private connectivity patterns where applicable.
- Source IP preservation behavior depending on target type and configuration.

### Example

```mermaid
flowchart TB
    U[Client] --> DNS[Route 53 / Enterprise DNS]
    DNS --> ALB[Application Load Balancer]
    ALB --> TG[Target Group]
    TG --> OCP[OCP Ingress / Approved Private Endpoint]
    OCP --> S1[Service Pod 1]
    OCP --> S2[Service Pod 2]
```

This is a conceptual pattern only. For ROSA/OCP on AWS, confirm the actual ingress exposure model, supported load-balancer integration, target type, network path, and whether an additional ALB is required. Avoid creating an ALB-to-ingress-to-proxy chain without a clear requirement.

## 10. Service mesh and discovery

A service mesh can provide a data plane proxy alongside workloads and a control plane that distributes service identity and traffic configuration.

Potential capabilities:
- Service-to-service mTLS.
- Traffic splitting and canary routing.
- Retries, timeouts, and circuit-breaking policies.
- Telemetry and service identity.
- Consistent policy enforcement.

A service mesh does not remove the need for application-level timeouts, idempotency, domain authorization, or correct retry semantics. Avoid enabling retries at multiple layers without a coordinated budget.

## 11. Connection management and graceful shutdown

Discovery may update quickly while existing TCP connections remain open. Plan:
- Connection pool maximum size and idle timeout.
- DNS refresh behavior and stale connection handling.
- Keep-alive and HTTP/2 multiplexing behavior.
- Readiness removal before process termination.
- Graceful shutdown and in-flight request draining.
- Termination grace period and pre-stop behavior where appropriate.
- Client retry behavior after connection reset, with idempotency protection.

During a rolling deployment, a pod should stop receiving new traffic before it exits, while allowing safe in-flight requests to finish within a bounded period.

## 12. Failover and multi-zone design

Consider:
- Multiple replicas across availability zones.
- Anti-affinity or topology spread constraints.
- Health-check thresholds and failover delay.
- Zone imbalance and cross-zone traffic costs.
- Capacity remaining after losing one zone.
- Connection draining during target removal.
- Whether retries can send traffic to a healthy alternate instance.
- Avoiding retry storms when an entire dependency is unhealthy.

A service with three replicas in one zone is not zone-resilient merely because it has three replicas.

## 13. Spring Boot client-side considerations

For Spring Boot services:
- Use service DNS names or platform-provided service names rather than pod IPs.
- Configure connection and response timeouts explicitly.
- Use bounded connection pools and concurrency.
- Understand DNS caching in the JVM/runtime.
- Avoid hard-coded instance lists.
- Use a service-mesh or platform routing mechanism where appropriate.
- Apply retries only to safe operations and coordinate with gateway/mesh policies.
- Propagate trace and correlation context.

Spring Cloud LoadBalancer can support client-side load balancing in supported Spring Cloud configurations. It is not required merely because an application runs on Kubernetes; Kubernetes Service DNS and platform routing may already satisfy discovery needs.

## 14. Observability and NFRs

Monitor:
- Requests and connections per target.
- Target health transitions and unhealthy duration.
- p50/p95/p99 latency by target and route.
- 4xx/5xx and connection-reset rates.
- DNS resolution failures and resolution latency.
- Connection pool active, idle, pending, and timeout counts.
- Retry rate and retry amplification.
- Cross-zone traffic and capacity distribution.
- Pod readiness transitions and termination duration.

Define SLOs for service availability and request latency. Test the system after losing one pod, one node, and one availability zone.

## 15. Anti-patterns

- **Hard-coded pod IPs:** instances change and callers become brittle.
- **Discovery without health:** traffic is sent to instances that cannot serve requests.
- **Liveness tied to every dependency:** transient dependency failure restarts all pods.
- **Stale DNS assumptions:** long-lived clients continue using removed addresses.
- **Too many balancing layers:** traffic path becomes hard to troubleshoot.
- **Blind retries:** overload or duplicate business effects are amplified.
- **Single-zone replicas:** multiple pods do not guarantee zone resilience.
- **No graceful drain:** requests fail during rolling deployments.
- **Unbounded connection pools:** callers overwhelm downstream services.
- **Mesh without ownership:** policies are enabled without clear debugging and operational responsibility.

## 16. Architecture decision record exercise

Create an ADR for service discovery and load balancing for a banking platform running on OCP/ROSA on AWS.

Include:
- Internal versus external service traffic.
- Kubernetes Service DNS and endpoint selection.
- OpenShift Route/Ingress exposure.
- ALB/NLB placement and why each is needed.
- Client-side versus server-side discovery decision.
- Health and readiness behavior.
- Load-balancing algorithm and session-affinity requirements.
- Connection draining and graceful shutdown.
- Multi-AZ topology and capacity after zone loss.
- Observability, latency, and availability SLOs.

## 17. Hands-on exercises

1. Create a Kubernetes Service for two replicas of a Spring Boot service.
2. Resolve the service DNS name from a second pod.
3. Scale the Deployment and observe endpoint changes.
4. Make one pod fail readiness and verify it stops receiving new traffic.
5. Compare startup, readiness, and liveness probe behavior.
6. Simulate graceful termination and observe in-flight requests.
7. Configure an ALB path-based routing design and document target health checks.
8. Compare round robin, least connections, and consistent hashing for a sample workload.
9. Test behavior when one pod, one node, and one zone become unavailable.
10. Measure client DNS caching and connection-pool behavior during endpoint changes.

## 18. Architect-level interview questions

1. What is the difference between service discovery and load balancing?
2. Compare client-side and server-side discovery.
3. How does Kubernetes Service DNS route traffic to pods?
4. What is the difference between a Service, Ingress, and OpenShift Route?
5. Explain startup, readiness, and liveness probes.
6. Why should liveness not depend on every downstream service?
7. Compare Layer 4 and Layer 7 load balancing.
8. When would you choose ALB versus NLB?
9. Which load-balancing algorithm would you use for long-lived connections?
10. How do you handle stale DNS and long-lived connection pools?
11. How do you drain traffic during a rolling deployment?
12. How would you design multi-AZ resilience for OCP workloads?
13. What changes when a service mesh is introduced?
14. How do you avoid retry storms during a dependency outage?
15. How would you troubleshoot uneven traffic distribution across pods?

## 19. Suggested interview answer

**Question: How do services discover and communicate with each other in an OCP on AWS environment?**

“I would use platform-native discovery for in-cluster communication rather than hard-coding pod IP addresses. Each service would have a Kubernetes Service with a stable DNS name, and the platform would maintain endpoint membership as pods become ready or unready. Readiness probes would control traffic eligibility, while startup and liveness probes would address startup and process-health concerns separately.

For external access, I would choose an OpenShift Route/Ingress or an AWS load-balancer integration based on the required exposure and network topology. ALB is appropriate for HTTP-aware routing, while NLB is useful for network-level use cases. I would not add both or introduce another proxy tier unless it provides a specific security, routing, or operational benefit.

I would distribute replicas across availability zones, configure health checks and graceful connection draining, and tune client timeouts and connection pools. I would monitor target health, per-pod traffic, latency, DNS errors, connection resets, and retry rates. Finally, I would test pod, node, and zone failures to verify that the remaining capacity meets the service SLO.”

## 20. Completion criteria

- [ ] Discovery and load balancing responsibilities are distinct and documented.
- [ ] Internal service names are stable; pod IPs are not hard-coded.
- [ ] Platform-native discovery is used where appropriate.
- [ ] Readiness, liveness, and startup probes have separate purposes.
- [ ] Load-balancing layer and algorithm match the traffic pattern.
- [ ] ALB/NLB/Route/Ingress placement is justified.
- [ ] DNS caching and connection-pool behavior are understood.
- [ ] Graceful shutdown and connection draining are tested.
- [ ] Multi-zone failure capacity is validated.
- [ ] Metrics, alerts, and service SLOs are defined.
