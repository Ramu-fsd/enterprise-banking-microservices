# Service Discovery — 02 Multiple Instances and Client-Side Load Balancing

**Author:** Ramu Boya  
[GitHub](https://github.com/ramu-fsd) · [LinkedIn](https://www.linkedin.com/in/ramuboya)

Run two instances of the same Customer Service application and let Payment Service discover and distribute calls across them using Eureka and Spring Cloud LoadBalancer.

## Projects

| Project | Default port | Responsibility |
|---|---:|---|
| `eureka-server` | 8761 | Service registry |
| `customer-service` | 8081 | Customer API; launch a second instance on 8083 |
| `payment-service` | 8082 | Calls logical service name through client-side load balancing |

## Prerequisites

- JDK 21
- Maven 3.9+
- PowerShell / Windows Terminal

## Build

```powershell
cd eureka-server
mvn clean verify

cd ..\customer-service
mvn clean verify

cd ..\payment-service
mvn clean verify
```

## Run the applications

Open four terminals.

### Terminal 1 — Eureka Server

```powershell
cd eureka-server
mvn spring-boot:run
```

Dashboard: `http://localhost:8761`

### Terminal 2 — Customer Service instance 1

```powershell
cd customer-service
mvn spring-boot:run
```

Default port: `8081`

### Terminal 3 — Customer Service instance 2

From the same `customer-service` directory, run:

```powershell
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8083"
```

Instance 2 uses port `8083`. Both processes register under the same logical application name `CUSTOMER-SERVICE`, but have different instance IDs.

### Terminal 4 — Payment Service

```powershell
cd payment-service
mvn spring-boot:run
```

Default port: `8082`

Wait for Eureka to show two `CUSTOMER-SERVICE` instances.

## Test load balancing

Call Payment Service several times:

```powershell
1..10 | ForEach-Object {
    curl.exe -s http://localhost:8082/api/payments/PAY-LB-1001/customer
}
```

The response includes the selected Customer Service instance's port and instance ID. With both instances healthy and registered, repeated calls should be distributed between available instances according to the configured client-side load-balancing behavior. Do not assume a strict alternating sequence.

You can also call the instances directly:

```powershell
curl.exe http://localhost:8081/api/customers/CUST-LB-1001
curl.exe http://localhost:8083/api/customers/CUST-LB-1001
```

## Observe instance registration

Open `http://localhost:8761` and inspect `CUSTOMER-SERVICE`. You should see two registered instances.

Stop one Customer Service terminal with Ctrl+C, wait for registry status to update, then repeat the Payment Service calls. Registry and client caches can take time to converge; do not expect instantaneous removal.

## Architecture

```mermaid
flowchart TB
    E[Eureka Server :8761]
    P[Payment Service :8082]
    LB[Spring Cloud LoadBalancer]
    C1[Customer Service instance 1 :8081]
    C2[Customer Service instance 2 :8083]
    C1 -->|register| E
    C2 -->|register| E
    P -->|discover CUSTOMER-SERVICE| E
    P --> LB
    LB --> C1
    LB --> C2
```

## Important concepts

- Multiple instances share one application/service name.
- Each instance needs a unique instance identity.
- The client-side load balancer selects an instance for a request.
- Registration, heartbeat, registry refresh and local caches affect discovery timing.
- Load balancing does not replace timeouts, retries, circuit breakers or health-aware operational design.
- This is a local learning topology, not a production high-availability setup.

## License

MIT. See `LICENSE`.
