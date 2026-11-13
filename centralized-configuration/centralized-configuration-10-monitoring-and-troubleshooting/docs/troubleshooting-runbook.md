# Troubleshooting runbook

| Symptom | Investigation |
|---|---|
| Config Server returns 5xx | Check application logs, Git URI, branch/label, credentials, DNS, and Git provider status |
| Client fails during startup | Check Config Data import URL, service name, profile, network route, TLS trust, and credentials |
| Old configuration appears | Check commit ID, branch/label, server cache/clone behavior, client refresh process |
| Prometheus target is down | Check container-to-host route, management port, endpoint exposure, firewall, and app process |
| High config fetch latency | Check Git latency, connection pool, DNS, TLS handshake, and server saturation |
| Vault-backed property missing | Check auth method, policy path, mount, KV version, and secret path |
| Bus refresh not received | Check broker connectivity, credentials, exchange, client Bus dependency, and actuator authorization |

Always preserve timestamps, correlation IDs, relevant redacted logs, config repository commit IDs, and deployment versions. Never attach raw secrets to incident tickets.
