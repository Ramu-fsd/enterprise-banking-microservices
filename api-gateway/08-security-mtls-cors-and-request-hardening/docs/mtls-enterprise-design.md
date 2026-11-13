# Enterprise mTLS design

## TLS versus mTLS

- TLS authenticates the server to the client and encrypts the connection.
- Mutual TLS additionally requires the client to present a certificate that the server validates.

## Suggested banking trust boundaries

| Hop | Common control | Notes |
|---|---|---|
| Public browser → edge | HTTPS + OAuth2/OIDC token | Browser usually does not hold an enterprise machine certificate |
| WAF/ALB → gateway | TLS or mTLS depending on platform support and policy | Document the actual termination point |
| Gateway → internal service | mTLS | Workload identity and internal CA trust |
| Gateway → partner API | mTLS where partner contract requires it | Partner certificate onboarding and rotation |

## Certificate lifecycle

1. Define identity model: SAN URI/DNS names, issuer and allowed workloads.
2. Issue certificates through approved enterprise PKI or Vault PKI.
3. Store private keys in a protected secret mechanism; never commit them.
4. Configure trust stores and peer-name verification.
5. Renew before expiry and support overlapping old/new trust during rotation.
6. Monitor expiry, issuance failures and handshake failures.
7. Revoke compromised certificates and distribute updated trust/revocation information.
8. Test rotation and emergency revocation in a non-production environment.

## Forwarded certificate identity

If an upstream proxy terminates client mTLS and forwards certificate identity in a header, the gateway must accept that header only from the trusted proxy path. The proxy must remove any caller-supplied header with the same name before setting its own. Network policy must prevent direct bypass of the proxy.

## OCP / AWS architecture discussion

For OCP on AWS, determine whether TLS terminates at AWS ALB, OpenShift router/Route, service mesh sidecar or application gateway. The selected component must own certificate validation and renewal responsibilities. Do not assume that enabling HTTPS on the public ALB automatically provides mTLS on the gateway-to-pod hop.
