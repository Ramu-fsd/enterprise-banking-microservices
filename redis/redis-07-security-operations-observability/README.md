# 07 — Security, Operations and Observability

A practical Redis security and production-operations module for backend engineers and solution architects, with banking and fintech examples.

## Learning objectives

- Secure Redis using network isolation, authentication, ACLs, and TLS.
- Apply least privilege to application identities.
- Manage credentials safely and rotate them without embedding secrets in code.
- Monitor Redis health, performance, memory, replication, and persistence.
- Build operational runbooks for incidents and upgrades.

## 1. Security architecture

Redis should not be exposed directly to the public internet. Place it in private network segments and permit access only from approved application workloads and operational tooling.

Recommended layers:
1. **Network isolation:** private subnets, security groups/firewall rules, restricted ingress and egress.
2. **Authentication:** require authenticated clients; avoid unauthenticated access.
3. **ACL authorization:** use named users with the minimum required commands and key patterns.
4. **Transport encryption:** enable TLS where supported and required by the deployment.
5. **Secret management:** retrieve credentials from a secret manager; do not commit them to Git.
6. **Operational access:** separate application identities from administrator identities and audit privileged access.

## 2. Authentication and ACLs

Redis supports ACL users, command permissions, and key-pattern restrictions.

Example commands (execute only in a disposable lab and adapt to your Redis version):

```redis
ACL SETUSER app-cache on >REPLACE_WITH_SECRET ~customer:* +get +set +del +expire +ttl
ACL GETUSER app-cache
ACL LIST
ACL WHOAMI
```

The `>` syntax supplies a password to the ACL command. Do not paste real secrets into shared terminals, shell history, tickets, or source control.

Prefer command allow-lists over broad permissions. A cache application may need only a small subset of commands. If the application uses Lua scripts, Streams, Pub/Sub, or cluster commands, explicitly review the required permissions rather than granting `+@all`.

Use separate identities for:
- Application cache access.
- Monitoring/read-only diagnostics.
- Deployment and maintenance automation.
- Platform administration.

## 3. TLS and network controls

TLS protects data in transit between clients and Redis when configured on both sides. Exact configuration depends on the Redis distribution, version, and managed service.

Operational checklist:
- Use private network connectivity.
- Restrict Redis and cluster-bus ports to approved peers.
- Validate server certificates and configure trusted CA material.
- Use client certificates if mutual TLS is required and supported.
- Rotate certificates before expiry and test renewal.
- Avoid disabling certificate validation to work around connection problems.

Redis Cluster uses additional node-to-node cluster-bus communication; secure and restrict that path as well.

## 4. Secret management and rotation

A safe credential lifecycle:
1. Create a new credential or ACL identity in the approved secret manager.
2. Make the new identity available to the application securely.
3. Deploy or refresh clients to use the new identity.
4. Verify successful authentication and normal traffic.
5. Revoke the old credential after all clients have migrated.
6. Record the change and confirm rollback procedures.

For zero/low-downtime rotation, overlapping credentials or identities may be used temporarily where supported. Never assume that updating a secret manager automatically updates an already-running application's connection pool; define refresh/restart behavior.

## 5. Operational diagnostics

Useful commands:

```redis
PING
INFO server
INFO clients
INFO memory
INFO stats
INFO replication
INFO persistence
SLOWLOG GET 20
LATENCY LATEST
CLIENT LIST
```

Use diagnostics carefully:
- `CLIENT LIST` can be large; restrict access and avoid dumping sensitive connection metadata into public logs.
- `SLOWLOG` helps identify slow command execution but does not measure all network/client-side latency.
- `LATENCY` facilities depend on configuration and workload.
- Compare metrics over time; one sample is rarely enough to identify a trend.

## 6. Metrics and dashboards

Build dashboards around service impact and Redis internals.

| Area | Signals |
|---|---|
| Availability | Ping/health checks, node state, failover events |
| Latency | Command latency percentiles, application Redis-call latency |
| Throughput | Commands/sec, ops/sec, network bytes |
| Memory | Used memory, RSS, fragmentation, maxmemory utilization |
| Cache behavior | Hits, misses, hit ratio, evictions, expirations |
| Connections | Connected clients, rejected connections, blocked clients |
| Replication | Role, connected replicas, replication offset/lag |
| Persistence | RDB/AOF status, last save, rewrite activity, errors |
| Slow operations | Slowlog count and command patterns |

Application-level metrics are essential: Redis server metrics alone do not reveal whether a cache miss is causing a database latency spike or whether a request is failing before reaching Redis.

## 7. Alerts and incident response

Alert on:
- Redis unavailable or repeated connection failures.
- Sustained high command latency.
- Memory pressure, unexpected evictions, or OOM write errors.
- Sudden cache hit-ratio decline with increased database load.
- Replica disconnection or excessive lag.
- Persistence failures or disk pressure.
- Unexpected client/connection growth.
- Repeated authentication failures or unusual administrative commands.

Incident response sequence:
1. Establish customer and service impact.
2. Identify affected node(s), applications, and recent changes.
3. Check availability, latency, memory, clients, replication, and persistence.
4. Mitigate using the relevant runbook; avoid unreviewed destructive commands.
5. Validate application recovery and downstream database load.
6. Capture timeline, root cause, and preventive actions.

## 8. Production operations

### Backups and restore
- Encrypt and store backups outside the Redis failure domain.
- Restrict backup access and apply retention.
- Test restore regularly in an isolated environment.
- Record measured RPO and RTO.

### Upgrades and maintenance
- Review Redis release notes and managed-service compatibility.
- Test client-library compatibility.
- Validate persistence and replication behavior.
- Use a staged rollout and rollback plan.
- Observe latency, errors, memory, and failover during the change.

### Capacity and resilience
- Load-test representative payloads and command mixes.
- Reserve memory and CPU headroom.
- Test node failure and network interruption.
- Ensure application timeouts and retries are bounded.
- Define cache fallback behavior and protect the database from a cache stampede.

## 9. Banking and fintech security patterns

- Do not place PAN, credentials, access tokens, or sensitive personal data in Redis unless explicitly approved by data classification and security controls.
- Minimize cached data and apply short retention where appropriate.
- Encrypt network traffic and restrict operator access.
- Keep audit-worthy financial events in durable systems; Redis monitoring logs are not a ledger.
- Apply separate ACL identities per application/service.
- Integrate credential lifecycle with the organization's secret manager and certificate authority.

## 10. Hands-on lab

Run a disposable Redis instance locally:

```bash
docker run --name redis-security-lab -p 127.0.0.1:6379:6379 -d redis:7
docker exec -it redis-security-lab redis-cli
```

Execute the safe inspection commands in `examples/security-observability.redis`. ACL examples are included as commented commands; set lab-only secrets before enabling them.

Cleanup:

```bash
docker rm -f redis-security-lab
```

The local container example is for learning, not a production security baseline. Production TLS, ACL, network, and secret-manager configuration must be validated against the deployed Redis version or managed service.

## 11. Interview questions

1. How do Redis ACLs differ from the legacy `requirepass` approach?
2. How would you enforce least privilege for a Spring Boot cache service?
3. How does TLS protect Redis traffic?
4. How would you rotate Redis credentials without downtime?
5. Why should Redis not be publicly exposed?
6. Which Redis metrics would you put on a production dashboard?
7. What does `SLOWLOG` show, and what does it not show?
8. How would you investigate a sudden cache hit-ratio drop?
9. How do you test Redis backup and restore?
10. How would you operate Redis securely in a regulated fintech environment?

## 12. Architecture exercise

Design a secured Redis service for a payment platform:
- Private network placement and restricted ingress.
- Per-service ACL users and least-privilege key/command permissions.
- TLS and certificate lifecycle.
- Secret-manager integration and credential rotation.
- Monitoring, alerting, audit, backup and restore.
- Incident and upgrade runbooks.

Include a threat model for credential leakage, unauthorized access, data exposure, denial of service, and operational misconfiguration.
