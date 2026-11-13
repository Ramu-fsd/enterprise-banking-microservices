# 09 — High Availability and Disaster Recovery

A practical architecture and lab section for designing resilient Spring Cloud Config Server and Vault dependencies for banking workloads.

## Learning objectives
- Understand Config Server redundancy and stateless horizontal scaling.
- Separate application availability from configuration control-plane availability.
- Design highly available Git, Vault, DNS, load balancing, and message-broker dependencies.
- Define health checks, timeouts, failover, backup, restore, RTO, and RPO.
- Practice a small multi-instance Config Server topology with a shared Git source.

## Architecture

```mermaid
flowchart TB
  LB[Internal Load Balancer] --> CS1[Config Server A]
  LB --> CS2[Config Server B]
  CS1 --> GIT[(Highly available Git remote)]
  CS2 --> GIT
  APP1[Account Service replicas] --> LB
  APP2[Payment Service replicas] --> LB
  CS1 --> V[Vault HA cluster]
  CS2 --> V
  GIT --> BK[Git backup / mirror]
  V --> VB[Vault snapshot + DR replication]
```

## Prerequisites
- Java 21, Maven 3.9+, Git, PowerShell
- Docker Desktop with Docker Compose
- Familiarity with Sections 02, 03, 05, 07 and 08

Spring Boot 3.4.4 and Spring Cloud 2024.0.1 are used.

## Run the local HA Config Server demo

This lab starts two independent Config Server processes against one shared local Git repository. It demonstrates endpoint redundancy; it is **not** a production HA Git or Vault deployment.

1. Start the local Git repository and servers:
   ```powershell
   .\scripts\run-ha-config-servers.ps1
   ```
   The script starts Config Server A on `8893` and B on `8894` in separate PowerShell windows.
2. Test both instances:
   ```powershell
   .\scripts\test-ha.ps1
   ```
3. Stop the two server windows with Ctrl+C.

## Key architecture decisions

### Config Server
- Run at least two stateless instances behind an internal load balancer.
- Use a shared protected Git remote, not separate local repositories.
- Keep credentials and encryption keys outside source control.
- Configure readiness and liveness checks and monitor upstream Git latency/errors.
- Use rolling deployment and backward-compatible configuration changes.

### Client-side resilience
- Decide whether configuration is mandatory at startup.
- Set explicit connection/read timeouts and bounded retries where supported.
- Consider local cached configuration behavior carefully; stale configuration can be risky for limits, authorization, and fraud controls.
- Define whether an application should fail startup or continue with a last-known-good snapshot.

### Vault
- Use a supported HA storage architecture and seal/unseal integration with KMS/HSM.
- Test snapshot restore and DR replication failover.
- Monitor lease renewal, token expiry, replication lag, and audit-device health.

## RTO and RPO examples (illustrative targets only)

| Component | Example RTO | Example RPO | Recovery approach |
|---|---:|---:|---|
| Config Server | 5 minutes | 0 for committed Git config | Route to healthy replica |
| Git config repository | 30 minutes | 5 minutes | Remote mirror / provider recovery |
| Vault secrets | 30 minutes | 5 minutes | Snapshot restore / DR promotion |
| RabbitMQ Bus | 15 minutes | Depends on event design | Rebuild broker; re-trigger refresh |

These are discussion examples, not universal targets. Business owners and risk teams must approve actual values.

## Build and test
Each Config Server is a separate Maven application. From each folder run `mvn clean package`. Maven and Docker have not been run in your Windows environment.
