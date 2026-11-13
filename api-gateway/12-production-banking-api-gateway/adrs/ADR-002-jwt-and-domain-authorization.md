# ADR-002: Separate Token Validation from Domain Authorization

- **Status:** Proposed
- **Decision:** Gateway validates token signature, issuer, audience, time claims, and coarse scopes. Domain services enforce object-level authorization and business entitlements.
- **Context:** A valid token does not prove access to every account, customer, or payment identifier in a request.
- **Consequences:** Authorization logic remains close to domain data; services must consistently implement policy and audit decisions.
- **Revisit when:** A centralized policy decision point is adopted; domain enforcement must still remain effective.
