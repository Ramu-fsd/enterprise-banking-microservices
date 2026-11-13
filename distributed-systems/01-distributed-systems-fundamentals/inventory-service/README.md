# Inventory Service

Owns sample stock quantities and the stock reservation API.

- Port: `8082`
- Java: 21
- Run: `mvn spring-boot:run`
- Tests: `mvn test`
- Health: `GET /actuator/health`

Stock is in memory and resets when the process restarts.
