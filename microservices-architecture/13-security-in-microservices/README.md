# 13. Security in Microservices

## Learning objectives

By the end of this section, you should be able to design security controls across the edge, service, data, messaging, and operational layers of an enterprise microservices platform.

## 1. Security is an end-to-end architecture concern

A secure microservices design does not stop at the API gateway. Every service must authenticate its caller, authorize the requested action, protect data, and emit useful audit evidence.

Core principles:

- **Zero Trust:** do not assume a request is safe because it originated inside a network.
- **Least privilege:** grant only the permissions required for a workload, user, or operator.
- **Defense in depth:** combine identity, network controls, application authorization, encryption, secrets management, and monitoring.
- **Secure by default:** deny access unless an explicit policy allows it.
- **Assume breach:** design for detection, containment, credential rotation, and recovery.

A useful trust-boundary inventory identifies browser-to-edge, edge-to-service, service-to-service, service-to-data-store, service-to-message-broker, and operator-to-platform paths.

## 2. OAuth 2.0 and OpenID Connect

OAuth 2.0 is an authorization framework. OpenID Connect (OIDC) adds an identity layer for authenticating end users.

Common flows:

| Flow | Typical use | Key consideration |
|---|---|---|
| Authorization Code + PKCE | Browser-based and mobile user sign-in | Use PKCE; validate redirect URIs and state/nonce |
| Client Credentials | Service-to-service access | Use workload identity or securely managed client credentials |
| Device Authorization | Constrained devices | Use only where the device interaction model requires it |

Avoid the deprecated implicit flow for new applications.

An enterprise identity provider (IdP), such as PingFederate, can authenticate users and issue tokens. The application should validate tokens rather than trusting decoded claims.

## 3. JWT validation

A JWT commonly contains a header, payload, and signature. Base64-decoding the first two parts does not validate the token.

A resource server should validate:

1. Cryptographic signature using trusted keys from the configured issuer/JWKS.
2. `iss` (issuer) against the expected identity provider.
3. `aud` (audience) against the API receiving the token.
4. `exp` and, where present, `nbf`.
5. Required scopes, roles, or other authorization claims.
6. Permitted algorithms and key-use constraints.

Plan for signing-key rotation and JWKS refresh. Do not accept an arbitrary key URL from an untrusted token header. Keep access tokens short-lived according to the risk and operational model; protect refresh tokens more carefully.

## 4. Authentication is not authorization

Authentication answers “who or what is calling?” Authorization answers “what may this caller do to this resource?”

- **RBAC:** permissions are associated with roles such as `PAYMENT_OPERATOR` or `READ_ONLY_AUDITOR`.
- **ABAC:** decisions use attributes such as customer ownership, account jurisdiction, transaction amount, device posture, or risk level.

For banking APIs, authorization should consider both the caller's permission and the specific resource. A user with `PAYMENT_READ` must not be able to read another customer's payment merely by changing an ID in the URL.

Enforce authorization close to the resource-owning service. Gateway checks are useful but are not a substitute for service-level authorization.

## 5. Service-to-service security and Zero Trust

For each service call, establish:

- Workload identity: which service is calling?
- Authentication: how is that identity proven?
- Authorization: which operation and resource are allowed?
- Transport protection: is the channel encrypted and, where required, mutually authenticated?
- Audit context: can the call be correlated to a user action or business transaction?

Use narrowly scoped service identities. Avoid shared credentials across unrelated services and avoid treating network location as identity.

## 6. TLS and mutual TLS

TLS protects confidentiality and integrity in transit. Mutual TLS (mTLS) additionally authenticates both ends of a TLS connection using certificates.

A common enterprise pattern is:

```text
Public browser
    |
    | HTTPS + OIDC/OAuth access token
    v
WAF / CDN / API Gateway
    |
    | mTLS with workload certificates
    v
Internal service mesh / service
    |
    | TLS or mTLS according to policy
    v
Downstream service
```

A public browser normally uses HTTPS plus an OIDC/OAuth token. Requiring client certificates from every public user is usually a different, explicitly managed client-certificate use case. For a typical web application, mTLS is more commonly used on controlled gateway-to-service and service-to-service connections.

Certificate lifecycle must include issuance, identity binding, trust-chain validation, renewal before expiry, revocation, rotation, and incident response. Automate short-lived workload certificates where the platform supports it.

## 7. Internal PKI and workload identity

An internal public-key infrastructure (PKI) issues and manages certificates for internal workloads and systems.

Architecture decisions include:

- Which CA is trusted by each workload?
- How are service identities represented in certificate SANs?
- How are certificates delivered and renewed?
- How are trust bundles distributed and rotated?
- What happens when a certificate is compromised?
- How are legacy workloads migrated without weakening verification?

Do not disable certificate validation to “fix” connectivity problems. Diagnose trust chains, SANs, expiry, hostname verification, and clock synchronization.

## 8. Secrets management with HashiCorp Vault

Keep passwords, API keys, signing material, and database credentials out of source code, container images, and plain-text configuration.

A secrets platform such as HashiCorp Vault can provide:

- Centralized secret storage and access policies.
- Workload authentication and short-lived tokens.
- Dynamic database credentials with leases.
- Credential rotation and revocation.
- Audit logging of secret access.

Typical lifecycle:

1. A workload authenticates to Vault using an approved workload identity method.
2. Vault policy limits the paths and operations available to that workload.
3. The workload obtains a secret or dynamic credential.
4. The application renews a lease when appropriate or requests a replacement.
5. On expiry, revocation, or rotation, the application refreshes its connection or credential safely.

Rotation is not complete merely because Vault changed a password. The application must consume the new credential, refresh or recreate affected connections, and handle overlap or cutover safely. Never log secret values.

## 9. Spring Security resource-server example

For a Spring Boot 3 / Spring Security 6 application using an OIDC issuer, a resource-server configuration can be expressed as:

```java
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable()) // Appropriate for a stateless bearer-token API;
                                         // reassess for cookie-based browser sessions.
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/payments/**")
                    .hasAuthority("SCOPE_payments.read")
                .requestMatchers(HttpMethod.POST, "/api/payments/**")
                    .hasAuthority("SCOPE_payments.write")
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
            .build();
    }
}
```

Example issuer configuration:

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://identity.example.com/issuer
```

The issuer URI is illustrative. Configure trusted issuer metadata and keys for the actual environment. Add method-level and domain-level checks for ownership, account access, limits, and transaction state. Do not rely only on URL patterns.

## 10. OWASP API risks and threat modeling

Use the OWASP API Security Top 10 as a review prompt, especially:

- Broken Object Level Authorization (BOLA).
- Broken Authentication.
- Broken Object Property Level Authorization.
- Unrestricted Resource Consumption.
- Broken Function Level Authorization.
- Unrestricted Access to Sensitive Business Flows.
- Server-Side Request Forgery (SSRF).
- Security Misconfiguration.
- Improper Inventory Management.
- Unsafe Consumption of APIs.

Threat-model important flows with STRIDE:

| Threat | Example | Typical controls |
|---|---|---|
| Spoofing | Fake service identity | mTLS, workload identity |
| Tampering | Payment request altered in transit | TLS, signatures where needed, integrity checks |
| Repudiation | Operator denies changing a limit | Tamper-resistant audit trail |
| Information disclosure | PII exposed in logs | Data minimization, redaction, access control |
| Denial of service | Expensive endpoint floods a service | Quotas, rate limits, bounded work |
| Elevation of privilege | Read-only user invokes approval API | Fine-grained authorization, separation of duties |

Threat-model assets, actors, entry points, trust boundaries, abuse cases, mitigations, and residual risks.

## 11. Protect data and infrastructure

- Classify data: public, internal, confidential, restricted, or the organization's equivalent.
- Encrypt network traffic with modern TLS configurations.
- Use managed encryption at rest and controlled key policies.
- Minimize PII in events, logs, traces, and error messages.
- Mask or tokenize sensitive fields where appropriate.
- Separate production and non-production identities and secrets.
- Restrict database, Redis, and Kafka access with network policy and authentication/authorization.
- Apply least privilege to cloud IAM roles, Kubernetes service accounts, and CI/CD identities.
- Scan dependencies, container images, infrastructure definitions, and source code.
- Keep security audit events distinct from verbose diagnostic logs.

## 12. Banking payment security reference flow

```text
Customer / Operations UI
  |
  | HTTPS + OIDC sign-in
  v
WAF / API Gateway
  | - TLS termination
  | - token validation (issuer, audience, expiry)
  | - coarse scopes, quotas, request limits
  |
  | mTLS + propagated identity context
  v
Payment Service
  | - fine-grained authorization
  | - ownership, limits, approval policy
  | - idempotency and fraud/risk checks
  |
  +------ mTLS ------> Account Service
  |
  +------ TLS/mTLS --> Risk Service
  |
  +------ TLS + ACL -> Kafka
  |
  +------ TLS + least-privilege DB identity --> Payment DB

Secrets and certificates:
Vault / internal PKI / workload identity

Security evidence:
Audit events + SIEM + distributed trace correlation
```

Example request lifecycle:

1. The customer authenticates through the enterprise IdP.
2. The UI calls the gateway with an access token over HTTPS.
3. The gateway validates token trust and applies edge controls.
4. The Payment Service validates the token or trusted propagated identity and enforces payment-level authorization.
5. Downstream service calls use workload identity and mTLS according to policy.
6. Database and broker credentials are obtained through controlled identity/secret mechanisms.
7. Audit events record actor, action, resource, decision, and correlation identifiers without exposing secrets or unnecessary PII.

A gateway must not become the only authorization enforcement point. A valid token does not imply permission to execute every operation.

## 13. Security non-functional requirements

Define measurable requirements with security, risk, operations, and compliance stakeholders. Examples to adapt:

| Area | Example requirement |
|---|---|
| Authentication | All protected APIs require validated identity |
| Authorization | Every payment operation enforces resource-level policy |
| Transport | All external and internal sensitive traffic is encrypted |
| Secrets | No static production credentials in source or images |
| Rotation | Credential/certificate rotation completes without unplanned service outage |
| Audit | Privileged and financial actions produce attributable audit records |
| Availability | Identity-provider failure behavior is explicitly defined |
| Abuse protection | Public APIs enforce per-client and per-identity limits |
| Recovery | Compromised credentials can be revoked and replaced within a defined target |

Set actual targets (for example, rotation time, audit delivery latency, and revocation propagation) from business risk and operational capabilities rather than copying arbitrary values.

## 14. Operational security checklist

- Review service identities and permissions periodically.
- Rotate certificates, secrets, signing keys, and database credentials.
- Alert on failed authentication spikes, authorization denials, unusual secret access, and privilege changes.
- Test expired, revoked, malformed, wrong-audience, and wrong-issuer tokens.
- Test certificate expiry and CA/trust-bundle rotation.
- Verify that logs and traces redact tokens, credentials, and sensitive payloads.
- Test IdP, Vault, and PKI dependency failures.
- Maintain incident runbooks for key compromise, credential leakage, and suspected data exposure.
- Review API inventory and remove obsolete endpoints and credentials.
- Include security tests in CI/CD and release gates.

## 15. Architecture decisions to document

For each significant decision, record context, options, decision, consequences, and owner.

1. Which IdP and OAuth/OIDC flows are supported?
2. Where are token validation and authorization enforced?
3. Which internal paths require mTLS?
4. How are workload identities and certificates issued?
5. How are secrets delivered, rotated, and revoked?
6. What data may appear in logs, events, and traces?
7. How are service-to-service permissions reviewed?
8. What is the fail-open/fail-closed behavior for IdP, Vault, and PKI outages?

## 16. Hands-on exercises

1. Configure a Spring Boot resource server to validate JWTs from a test issuer.
2. Reject tokens with wrong issuer, audience, expiry, or insufficient scope.
3. Add method-level authorization to a payment approval operation.
4. Demonstrate BOLA prevention by checking account ownership in the service.
5. Configure a local TLS/mTLS test between two services and inspect certificate SANs and trust chains.
6. Store a database credential in Vault and demonstrate safe rotation in a non-production environment.
7. Add structured audit events with actor, action, resource, outcome, and correlation ID.
8. Create a STRIDE threat model for a payment initiation flow.

## 17. Architect-level interview questions

1. Why is API-gateway authentication not sufficient for a microservices platform?
2. Explain OAuth 2.0 versus OIDC and when you would use Authorization Code + PKCE versus Client Credentials.
3. How do you validate a JWT beyond decoding its payload?
4. How do issuer, audience, scopes, roles, and resource ownership differ?
5. Where would you enforce mTLS in a browser-to-service architecture?
6. How would you rotate internal CA certificates without taking down services?
7. How does Vault dynamic database credential rotation affect connection pools?
8. How would you design authorization for a payment approval workflow with maker-checker controls?
9. What is BOLA, and how would you prevent it in a REST API?
10. How should a service behave if the IdP or Vault becomes unavailable?
11. How do you prevent PII and bearer tokens from leaking into logs and traces?
12. How would you contain a compromised service identity?

## 18. Suggested repository structure

```text
13-security-in-microservices/
├── README.md
└── security-architecture-checklist.md
```

## Further reading

- OAuth 2.0 Security Best Current Practice (RFC 9700): https://www.rfc-editor.org/rfc/rfc9700
- OpenID Connect Core: https://openid.net/specs/openid-connect-core-1_0.html
- OWASP API Security Top 10: https://owasp.org/API-Security/
- Spring Security Reference: https://docs.spring.io/spring-security/reference/
- HashiCorp Vault documentation: https://developer.hashicorp.com/vault/docs
