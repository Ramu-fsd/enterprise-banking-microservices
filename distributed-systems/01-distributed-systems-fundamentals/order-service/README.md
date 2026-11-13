# Order Service

Owns order acceptance and invokes Inventory Service over HTTP.

- Port: `8081`
- Java: 21
- Run: `mvn spring-boot:run`
- Tests: `mvn test`
- Health: `GET /actuator/health`

Configure `INVENTORY_BASE_URL`; the default is `http://localhost:8082`.
