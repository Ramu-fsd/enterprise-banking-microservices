# 04 — Service Communication

Learn how microservices communicate using synchronous request-response APIs and asynchronous events. This module implements synchronous REST communication with Spring `RestClient`; the Kafka section explains the asynchronous alternative and prepares for the dedicated Kafka modules later in this repository.

**Author:** Ramu Boya  
[GitHub](https://github.com/ramu-fsd) · [LinkedIn](https://www.linkedin.com/in/ramuboya)

## Projects

| Project | Responsibility | Port |
|---|---|---:|
| `customer-service` | Exposes customer data through a REST API | 8081 |
| `payment-service` | Calls Customer Service through Spring `RestClient` | 8082 |

## Prerequisites

- JDK 21
- Maven 3.9+
- PowerShell / Windows Terminal

## Build

```powershell
cd customer-service
mvn clean verify

cd ..\payment-service
mvn clean verify
```

## Run

Terminal 1 — Customer Service:

```powershell
cd customer-service
mvn spring-boot:run
```

Terminal 2 — Payment Service:

```powershell
cd payment-service
mvn spring-boot:run
```

Terminal 3 — test:

```powershell
curl.exe http://localhost:8081/api/customers/CUST-5001
curl.exe http://localhost:8082/api/payments/PAY-5001
```

## Change downstream URL

Payment Service reads `CUSTOMER_SERVICE_URL` from the environment:

```powershell
$env:CUSTOMER_SERVICE_URL = "http://localhost:8081"
mvn spring-boot:run
```

## Communication patterns

- **Synchronous REST:** caller waits for a response. Implemented in this module.
- **Asynchronous messaging:** producer publishes an event and continues; consumers process it independently. Kafka concepts and a payment event contract are covered in `docs/03-asynchronous-messaging.md`. Executable Kafka producer/consumer examples are in the separate `kafka` and `kafka-examples` folders.
- **gRPC:** contract-first RPC using Protocol Buffers; covered conceptually in `docs/04-grpc-overview.md`.

## Scope and limitations

The sample uses in-memory data and a direct REST call. It intentionally does not implement authentication, service discovery, retries, circuit breakers, distributed tracing, Kafka runtime, schema registry or durable persistence. These concerns are covered in subsequent modules. A synchronous downstream outage can fail the caller; do not treat this sample as production-ready payment processing.

## License

MIT. See `LICENSE`.
