# 08 — Security, mTLS, CORS and Request Hardening

This section focuses on protecting the API gateway edge. It complements (rather than replaces) Section 04's JWT/OAuth2 authentication module.

## Scope

- CORS policy for browser-based clients
- Security response headers
- Request-header hygiene
- HTTP method and path allowlisting
- Request-size and timeout considerations
- mTLS architecture and certificate lifecycle
- Trust boundaries for public browser traffic versus service-to-service traffic

## Architecture

```mermaid
flowchart LR
  B[Browser] -->|HTTPS + CORS| E[WAF / ALB / Ingress]
  E --> G[API Gateway]
  G -->|JWT validation + request policy| S[Backend service]
  G <-->|mTLS with internal PKI| S
  V[Vault / PKI] -. certificate lifecycle .-> G
  V -. certificate lifecycle .-> S
```

The diagram shows a common enterprise pattern. Exact TLS termination and mTLS enforcement depend on the network topology and platform configuration.

## Run the demo

From this directory:

```powershell
mvn clean package
mvn -pl gateway-service -am spring-boot:run
```

In another terminal:

```powershell
mvn -pl account-service spring-boot:run
```

Try a request:

```powershell
Invoke-RestMethod http://localhost:8080/api/accounts/1001
```

Inspect response headers:

```powershell
curl.exe -i http://localhost:8080/api/accounts/1001
```

The local lab uses HTTP to keep setup simple. Do not use this transport configuration in production. Terminate TLS at an approved edge and protect internal hops according to the organization's security architecture.

## CORS quick test

CORS is enforced by browsers, not by PowerShell or curl. Send a preflight request:

```powershell
curl.exe -i -X OPTIONS http://localhost:8080/api/accounts/1001 `
  -H "Origin: https://banking.example.com" `
  -H "Access-Control-Request-Method: GET" `
  -H "Access-Control-Request-Headers: authorization,content-type"
```

The configured allowlist is `https://banking.example.com`. Change it to the exact approved UI origins for your environment. Avoid wildcard origins when credentials are enabled.

## Important mTLS distinction

A normal public browser application generally does not present an enterprise-issued client certificate to every API request. Browser-to-edge authentication is commonly HTTPS plus OAuth2/OIDC tokens (and possibly other controls). mTLS is more commonly used on trusted machine-to-machine hops, such as:

- API Gateway to internal microservice
- Gateway to a private partner API
- Service to service across a controlled network boundary

If a public-facing partner workflow explicitly requires client certificates, that is a deliberate client-certificate onboarding design—not something to assume for every browser user.

## Production deployment notes

- Configure TLS at the selected edge component (WAF, ALB, Ingress/Route or gateway) and document where TLS terminates.
- For mTLS, define trust anchors, certificate subject/SAN mapping, revocation/expiry handling and rotation ownership.
- Use Vault PKI or the enterprise CA for issuance and renewal where approved; do not hardcode private keys in source control or container images.
- If TLS terminates before the gateway, understand exactly how client-certificate identity is conveyed and protected. Never trust arbitrary forwarded certificate headers from the public internet.
- Enforce authorization in the domain service as well as at the gateway.
- Keep CORS origins, methods and headers minimal.
- Remove hop-by-hop or spoofable identity headers and set trusted identity context only after authentication.
- Do not log bearer tokens, cookies, private keys, full payment payloads or sensitive personal data.

## Files

- `gateway-service/src/main/resources/application.yml`: CORS and gateway header policy.
- `gateway-service/src/main/java/.../GatewaySecurityConfiguration.java`: reactive security chain and CORS configuration.
- `docs/`: mTLS design, certificate lifecycle, request-hardening checklist and threat model.

## Exercises

1. Add the exact staging UI origin to the CORS allowlist.
2. Verify that an unapproved origin receives no `Access-Control-Allow-Origin` response.
3. Add a second route with a narrower allowed method policy.
4. Draw your organization's TLS termination points from browser to OCP workload.
5. Design certificate renewal and emergency revocation for gateway-to-service mTLS.
6. Explain why CORS is not an API authorization mechanism.

## Interview checkpoints

- Difference between TLS and mTLS.
- Why a browser's public API call is not automatically an mTLS use case.
- CORS preflight and credentialed requests.
- Where TLS terminates in an ALB / Ingress / gateway architecture.
- Certificate rotation, trust stores, SAN validation and revocation.
- Why forwarded client-certificate headers must be trusted only from a controlled proxy.
