# ADR-001: Define Edge Layer Responsibilities

- **Status:** Proposed
- **Decision:** Assign WAF threat filtering, ALB ingress distribution, OpenShift exposure, and Spring Cloud Gateway API policies distinct responsibilities. Avoid duplicating the same policy at every layer.
- **Context:** Multiple edge products can overlap in TLS termination, routing, and filtering.
- **Consequences:** Easier ownership and troubleshooting; requires an explicit network and security responsibility matrix.
- **Revisit when:** Platform standards change or a service mesh/API management platform is introduced.
