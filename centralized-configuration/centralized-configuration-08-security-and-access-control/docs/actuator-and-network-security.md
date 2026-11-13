# Actuator and network security

The lab exposes only `health` and `info`. Production controls should include:
- Keep management endpoints on a private interface/network where possible.
- Require authentication for operational endpoints and separate read-only monitoring from administrative actions.
- Do not expose `/env`, `/configprops`, `/heapdump`, `/threaddump`, `/loggers`, `/refresh`, or `/busrefresh` publicly.
- Restrict Config Server access to approved application networks and CI/CD identities.
- Apply ingress/WAF policy, rate limits, request-size limits, and audit logging.
- Redact Authorization headers and credentials in logs.
