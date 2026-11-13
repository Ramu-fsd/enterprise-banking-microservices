# API Gateway vs Other Edge Components

| Component | Main concern | Typical capabilities |
|---|---|---|
| DNS | Resolve hostname | Records, health-based answers |
| CDN | Deliver/cache content near users | Static content caching, edge delivery |
| WAF | Filter malicious web traffic | Managed rules, IP/reputation controls |
| Network/Application Load Balancer | Distribute connections/requests | Health checks, balancing, TLS options |
| Kubernetes Ingress / Gateway API | Expose cluster services | Host/path routing, TLS, controller integration |
| API Gateway | API-specific edge policy | API routing, auth integration, quotas, transformations, analytics |
| Service mesh | East-west service communication | mTLS, retries, telemetry, service identity |

These products overlap. Choose based on required capabilities and avoid assuming that every deployment needs a separate instance of every component.
