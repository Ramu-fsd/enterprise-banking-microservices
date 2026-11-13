# 06 — Dynamic Refresh and Spring Cloud Bus

A self-contained Java 21 lab demonstrating configuration refresh in a Spring Cloud Config Client and broadcast refresh with Spring Cloud Bus over RabbitMQ.

## Learning outcomes
- Understand why changing a Git-backed property does not automatically update an already-running application.
- Refresh a client locally through `POST /actuator/refresh`.
- Broadcast refresh to multiple service instances through Spring Cloud Bus.
- Use `@RefreshScope` for beans that must be recreated after refresh.
- Understand RabbitMQ's role as the Bus transport and the operational/security requirements.

## Architecture

```mermaid
flowchart LR
  G[Git config repository] --> CS[Config Server :8891]
  CS --> C1[Account Client A :8092]
  CS --> C2[Account Client B :8093]
  R[(RabbitMQ :5672)] --- CS
  R --- C1
  R --- C2
  O[Operator / CI pipeline] -->|POST /actuator/busrefresh| CS
```

## Prerequisites
- JDK 21, Maven 3.9+, Git, Docker Desktop, PowerShell
- Docker Compose plugin

Spring Boot 3.4.4 and Spring Cloud 2024.0.1 are used.

## Run

Open PowerShell in this folder.

**1. Start RabbitMQ:**
```powershell
docker compose up -d
```
RabbitMQ management UI: http://localhost:15672 (demo credentials: `guest` / `guest`).

**2. Start Config Server (Terminal 1):**
```powershell
.\scripts\run-config-server.ps1
```

**3. Start client instance A (Terminal 2):**
```powershell
$env:SERVER_PORT="8092"
.\scripts\run-account-client.ps1
```

**4. Start client instance B (Terminal 3):**
```powershell
$env:SERVER_PORT="8093"
.\scripts\run-account-client.ps1
```

**5. Test current value (Terminal 4):**
```powershell
.\scripts\test-refresh.ps1
```

## Perform a Bus refresh

1. Edit `config-repo/account-service-dev.yml`, changing `account.transfer.daily-limit`.
2. Commit the change:
   ```powershell
   git -C .\config-repo add .
   git -C .\config-repo commit -m "Update development transfer limit"
   ```
3. Trigger the broadcast:
   ```powershell
   Invoke-RestMethod -Method Post -Uri http://localhost:8891/actuator/busrefresh
   ```
4. Query both instances:
   ```powershell
   Invoke-RestMethod http://localhost:8092/api/accounts/config
   Invoke-RestMethod http://localhost:8093/api/accounts/config
   ```

Both instances should report the new value after the Bus event is received.

## Local refresh versus Bus refresh
- `POST /actuator/refresh` refreshes configuration in the instance receiving that request.
- `POST /actuator/busrefresh` on a Bus-enabled application broadcasts a refresh event to connected instances.
- Bus refresh does not itself commit or pull configuration changes into Git. The Config Server reads the updated repository when clients request configuration; this lab uses a local Git repository and the Config Server Git backend.
- A production rollout should authenticate and authorize refresh triggers, audit changes, control blast radius, and avoid exposing management endpoints publicly.

## Cleanup
```powershell
docker compose down
```

Maven execution and Docker startup have not been run in your Windows environment; validate locally before treating this as a working deployment.
