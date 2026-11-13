# Service Discovery — 01 Eureka Server and Clients

**Author:** Ramu Boya  
[GitHub](https://github.com/ramu-fsd) · [LinkedIn](https://www.linkedin.com/in/ramuboya)

Learn how services register themselves with a service registry and discover other services by logical application name instead of hard-coded host/port values.

## Projects

| Project | Port | Responsibility |
|---|---:|---|
| `eureka-server` | 8761 | Service registry |
| `customer-service` | 8081 | Registers as `CUSTOMER-SERVICE` |
| `payment-service` | 8082 | Registers as `PAYMENT-SERVICE`, discovers Customer Service |

## Prerequisites

- JDK 21
- Maven 3.9+
- IntelliJ IDEA or another Java IDE

## Build

Run from each project directory:

```powershell
cd eureka-server
mvn clean verify

cd ..\customer-service
mvn clean verify

cd ..\payment-service
mvn clean verify
```

## Run order

Open three terminals.

Terminal 1 — Eureka Server:

```powershell
cd eureka-server
mvn spring-boot:run
```

Open the registry dashboard at `http://localhost:8761`.

Terminal 2 — Customer Service:

```powershell
cd customer-service
mvn spring-boot:run
```

Terminal 3 — Payment Service:

```powershell
cd payment-service
mvn spring-boot:run
```

Wait for both clients to register. The Eureka dashboard should show `CUSTOMER-SERVICE` and `PAYMENT-SERVICE`.

## Test service discovery

Call Payment Service:

```powershell
curl.exe http://localhost:8082/api/payments/PAY-DS-1001/customer
```

Payment Service calls the logical service name `CUSTOMER-SERVICE` through Spring Cloud LoadBalancer. It does not contain a hard-coded customer-service host or port in its application code.

Call Customer Service directly:

```powershell
curl.exe http://localhost:8081/api/customers/CUST-DS-1001
```

## How it works

1. Eureka Server starts and exposes the registry dashboard.
2. Customer and Payment services register their application name and instance details.
3. Payment Service asks the discovery/load-balancing client for an instance of `CUSTOMER-SERVICE`.
4. The HTTP client sends the request to the selected instance.
5. Eureka clients periodically renew their registration leases.

## Important notes

- This is a local single-registry learning setup, not a highly available production registry.
- Eureka registration and discovery are eventually consistent; do not assume every instance is instantly visible.
- In orchestrated environments such as Kubernetes or OpenShift, platform-native service discovery may be preferable. Choose based on platform architecture.
- Production deployments need security, TLS, health checks, multiple registry instances where appropriate, observability and failure testing.
- Maven compilation has not been verified in your environment; validate with `mvn clean verify` on your Windows machine.

## License

MIT. See `LICENSE`.
