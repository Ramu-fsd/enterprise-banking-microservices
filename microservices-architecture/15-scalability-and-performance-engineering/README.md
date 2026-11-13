# 15. Scalability and Performance Engineering

## Learning objectives

Design, measure, and operate microservices that meet business throughput, latency, availability, and cost targets under normal, peak, and failure conditions. Examples use a high-volume banking and payment platform.

## 1. Scalability and performance are related but different

- **Scalability** is the ability to handle increased workload by adding or reallocating resources while maintaining acceptable behavior.
- **Performance** describes how efficiently the system responds and processes work at a given load.
- **Capacity** is the workload a system can sustain while meeting its service objectives.
- **Elasticity** is the ability to adjust resources as demand changes.

A system can scale horizontally and still perform poorly because of a slow database, lock contention, excessive network calls, or an overloaded downstream dependency.

## 2. Horizontal vs vertical scaling

| Approach | Meaning | Advantages | Constraints |
|---|---|---|---|
| Vertical | Add CPU/RAM to an instance | Simple; may help stateful or single-node bottlenecks | Hardware ceiling; larger failure unit |
| Horizontal | Add more instances/pods | Capacity and availability; supports distributed workloads | Requires statelessness or externalized state; coordination overhead |

Prefer horizontal scaling for stateless API services where the workload can be distributed. Stateful systems need an explicit partitioning, replication, or sharding strategy.

## 3. Understand workload and capacity

Before selecting infrastructure, characterize the workload:

- Average and peak requests per second (RPS).
- Business transactions per second (TPS).
- Read/write ratio and payload sizes.
- Traffic burstiness and seasonality.
- Concurrency and request arrival patterns.
- Dependency latency and connection limits.
- Batch workloads and background consumers.
- Geographic distribution and tenant skew.

Do not treat RPS and TPS as interchangeable. One business transaction may trigger several API requests or internal operations.

### Little's Law

For a stable system:

\[
L = \lambda W
\]

Where:
- \(L\) = average number of items in the system (concurrency/in-flight work).
- \(\lambda\) = average arrival or throughput rate.
- \(W\) = average time spent in the system.

Example: at 500 requests/second and 0.2 seconds average response time, the average in-flight request count is approximately 100. This is a planning relationship, not a guarantee of safe capacity.

## 4. Latency engineering

Measure latency distributions rather than relying only on averages.

- p50: typical request experience.
- p90/p95: slower tail of requests.
- p99/p99.9: high-percentile tail behavior.

Averages can hide a small but important group of very slow transactions. Define end-to-end latency budgets and allocate them to gateway, service processing, database, and downstream calls.

Example budget for a payment inquiry API (illustrative):

| Component | Budget |
|---|---:|
| Gateway and network | 40 ms |
| Application processing | 60 ms |
| Account service | 80 ms |
| Database access | 70 ms |
| Response and safety margin | 50 ms |
| Total target | 300 ms |

Budgets must account for actual network topology, retries, queuing, and tail latency. Avoid adding multiple independent p99 values and assuming the sum is a mathematically accurate end-to-end p99.

## 5. Load balancing and request distribution

Common strategies:

- Round robin.
- Least connections.
- Weighted distribution.
- Consistent hashing for affinity or partition-aware routing.
- Latency- or health-aware routing.

Use health checks and connection draining during deployments. Avoid sticky sessions unless required; externalize session state when possible. A load balancer cannot solve a bottleneck in a shared database or downstream service.

## 6. Kubernetes / OpenShift scaling

Kubernetes Horizontal Pod Autoscaler (HPA) adjusts replica count based on observed metrics. It can use CPU, memory, or custom/external metrics, subject to cluster and metrics configuration.

Illustrative HPA manifest:

```yaml
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: payment-service
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: payment-service
  minReplicas: 3
  maxReplicas: 20
  metrics:
    - type: Resource
      resource:
        name: cpu
        target:
          type: Utilization
          averageUtilization: 65
  behavior:
    scaleUp:
      stabilizationWindowSeconds: 30
    scaleDown:
      stabilizationWindowSeconds: 300
```

This is an example, not a universal production configuration. Tune min/max replicas, metric targets, stabilization windows, scaling policies, and cluster capacity using load-test results.

### Requests and limits

```yaml
resources:
  requests:
    cpu: "500m"
    memory: "768Mi"
  limits:
    cpu: "2"
    memory: "1536Mi"
```

- Requests influence scheduling and CPU/memory utilization calculations.
- CPU limits can cause throttling when a container tries to use more than its limit.
- Memory limit breaches can cause OOM termination.
- Incorrect requests can cause poor placement or misleading HPA behavior.

For OpenShift/ROSA, also consider cluster autoscaler or machine autoscaling, quotas, pod disruption budgets, topology spread, anti-affinity, and available node capacity. HPA cannot create capacity if the cluster has no room for additional pods.

## 7. JVM and Spring Boot performance

Measure before tuning. Useful areas include:

- Heap sizing and garbage-collection behavior.
- Allocation rate and object churn.
- Thread pools and queue lengths.
- Virtual threads versus platform threads for blocking workloads.
- Connection-pool sizing and wait time.
- Serialization, JSON mapping, and payload size.
- Startup time and readiness behavior.
- JIT warm-up and runtime profiling.

Java 21 virtual threads can simplify high-concurrency blocking I/O workloads, but they do not make CPU-bound work faster or remove downstream limits. Avoid unbounded concurrency and ensure database, HTTP, and broker pools are sized safely.

Do not increase thread counts blindly. More threads can increase context switching, memory use, queueing, and contention.

## 8. Database performance and connection pools

Database bottlenecks often limit application scale.

Review:
- Query plans, indexes, selectivity, and table statistics.
- N+1 query patterns and unnecessary round trips.
- Lock contention, long transactions, and isolation requirements.
- Connection-pool active/idle/pending counts and acquisition latency.
- Database CPU, IOPS, storage latency, and connection limits.
- Read replicas, partitioning, and caching where appropriate.

A pool-sizing starting point must be validated against database capacity and workload. Multiplying a large connection pool by many replicas can overwhelm the database.

Illustrative HikariCP settings:

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 2000
      max-lifetime: 1500000
```

Values are examples only. Set pool size, timeouts, and lifetime based on the database, driver, network, replica count, and observed query behavior.

## 9. Kafka throughput and consumer scaling

Kafka throughput depends on more than adding consumers.

Key factors:
- Partition count and key distribution.
- Producer batching, compression, acknowledgments, and in-flight requests.
- Broker disk/network capacity and replication factor.
- Consumer processing time, poll behavior, and commit strategy.
- Consumer group size and partition assignment.
- Rebalances, retries, and dead-letter handling.

Within a consumer group, useful parallelism for a topic is bounded by its partition count. Adding more consumers than partitions does not increase active parallelism for that topic.

Choose keys to preserve the required ordering while avoiding hot partitions. Measure lag, processing duration, retry rate, and broker health. Do not increase partitions without considering key mapping and ordering implications.

## 10. Caching and performance

Caching can reduce repeated reads and protect downstream systems, but it introduces consistency and operational complexity.

Evaluate:
- Cache hit ratio and latency.
- TTL and invalidation strategy.
- Hot keys and uneven distribution.
- Stampede protection and request coalescing.
- Memory pressure and eviction behavior.
- Stale-data tolerance by business operation.

Never rely on a cache as the authoritative source for financial balances or ledger state unless the architecture explicitly defines its correctness and recovery model.

## 11. Backpressure and overload protection

When arrival rate exceeds sustainable processing capacity, queues grow and latency can increase dramatically.

Controls include:
- Bounded queues and bounded concurrency.
- Admission control and rate limiting.
- Load shedding for low-priority work.
- Bulkheads for independent dependencies.
- Timeouts and deadlines.
- Circuit breakers and controlled retries.
- Kafka consumer pause/resume or controlled concurrency.
- Graceful degradation for noncritical features.

Retries can amplify overload. Use retry budgets, exponential backoff with jitter, and idempotency. Avoid retrying non-idempotent operations without a safe deduplication strategy.

## 12. Load and performance testing

Test a representative environment and realistic data shape.

| Test type | Purpose |
|---|---|
| Load test | Validate expected normal and peak traffic |
| Stress test | Find the breaking point |
| Spike test | Evaluate sudden traffic bursts |
| Soak test | Detect leaks and gradual degradation |
| Capacity test | Determine sustainable throughput and headroom |
| Failover test | Validate performance during dependency or instance loss |

Define test objectives before running:
- Workload model and ramp-up.
- Target RPS/TPS and concurrency.
- Payload size and read/write mix.
- Test duration and warm-up.
- p50/p95/p99 latency and error rate.
- Resource saturation and dependency metrics.
- Data cleanup and environment safety.

Tools may include JMeter, Gatling, k6, and controlled production canaries. Never run load tests against production without explicit authorization and a safety plan.

## 13. Capacity planning example

Suppose a payment API must handle a peak of 1,200 requests/second. A tested pod sustains 100 requests/second while meeting latency and error objectives.

A naive capacity estimate is:

\[
\text{Pods} = \frac{1200}{100} = 12
\]

If the design requires 30% headroom:

\[
\text{Planned pods} = \lceil 12 \times 1.3 \rceil = 16
\]

This is only a first estimate. Validate across failure scenarios, uneven traffic, deployment surge, downstream limits, autoscaling delay, and cluster capacity. Confirm that the database and dependent services can support the aggregate load.

## 14. Performance NFRs

Define workload and targets with business stakeholders. Example template:

| NFR | Example target (illustrative) |
|---|---|
| Throughput | 1,200 API requests/second at peak |
| Latency | p95 under 250 ms; p99 under 500 ms |
| Error rate | Less than 0.1% for eligible requests |
| Headroom | 30% capacity above forecast peak |
| Scale-out | Add required replicas within an agreed time |
| Availability | Defined service availability objective |
| Recovery | Performance returns to target after instance loss |
| Data | No loss of committed financial transactions |
| Cost | Capacity remains within approved infrastructure budget |

Always specify the workload, percentile, measurement window, dependencies, and exclusions. Targets above are examples, not universal recommendations.

## 15. Performance troubleshooting playbook

When latency rises:

1. Confirm customer impact and scope by route, tenant, region, and version.
2. Compare rate, errors, latency, and saturation.
3. Inspect traces to identify slow service or dependency spans.
4. Check JVM GC, CPU throttling, thread pools, and queue depth.
5. Check database query latency, locks, and connection-pool waits.
6. Check Kafka lag, partition skew, consumer throughput, and rebalances.
7. Check Redis hit ratio, hot keys, and latency.
8. Compare deployment/configuration changes and traffic patterns.
9. Mitigate safely: rollback, scale within dependency limits, shed load, or disable noncritical work.
10. Verify recovery and document root cause and follow-up actions.

## 16. Hands-on exercises

1. Create a baseline load test for a Spring Boot payment API.
2. Record p50, p95, p99, throughput, and error rate.
3. Deploy an HPA and observe scale-up/scale-down behavior.
4. Compare CPU-based scaling with a custom request-rate or queue-depth metric.
5. Introduce a slow database query and inspect pool wait time.
6. Compare platform threads and Java 21 virtual threads for a blocking I/O workload.
7. Increase Kafka consumer processing time and observe lag.
8. Simulate a hot Kafka partition and evaluate key distribution.
9. Add bounded concurrency and backpressure to a downstream integration.
10. Run a soak test and inspect heap, GC, and connection-pool trends.

## 17. Architect-level interview questions

1. How do you calculate capacity for a service expected to handle 5,000 TPS?
2. Explain horizontal versus vertical scaling and when each is appropriate.
3. What is the relationship between latency, throughput, and concurrency?
4. How would you configure HPA for a Spring Boot service on OpenShift?
5. Why might HPA fail to scale even when CPU is high?
6. How do CPU requests and limits affect scheduling and throttling?
7. How do you size HikariCP across 20 service replicas?
8. How do Java 21 virtual threads change the concurrency model, and what bottlenecks remain?
9. How do Kafka partitions constrain consumer parallelism?
10. How would you identify and fix a hot partition?
11. Why can retries worsen an overloaded system?
12. How do you define a performance NFR that can be objectively tested?
13. How would you plan capacity for a peak event with 30% headroom?
14. What is your approach to performance regression testing in CI/CD?

## 18. Suggested repository structure

```text
15-scalability-and-performance-engineering/
├── README.md
└── performance-capacity-readiness-checklist.md
```

## Further reading

- Kubernetes HPA: https://kubernetes.io/docs/tasks/run-application/horizontal-pod-autoscale/
- OpenShift documentation: https://docs.openshift.com/
- Java 21 documentation: https://docs.oracle.com/en/java/javase/21/
- Apache Kafka documentation: https://kafka.apache.org/documentation/
- Apache JMeter: https://jmeter.apache.org/
- Gatling documentation: https://docs.gatling.io/
- k6 documentation: https://grafana.com/docs/k6/latest/
