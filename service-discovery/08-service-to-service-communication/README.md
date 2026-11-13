# Service Discovery 1.8 – Secure Service-to-Service Communication with mTLS

Java 21 / Spring Boot 4.1.2 / Spring Cloud 2025.1.4 learning project demonstrating mutual TLS between two Spring Boot services. This section focuses on workload identity and transport-level authentication, rather than browser-to-gateway authentication.

## Learning objectives

- Understand TLS versus mutual TLS
- Understand client and server certificates
- Create a local Certificate Authority (CA) for a lab
- Configure a Spring Boot service as an HTTPS server requiring client certificates
- Configure another service as an mTLS client
- Distinguish transport authentication from JWT authorization
- Understand certificate rotation and internal PKI practices

## Architecture

```mermaid
flowchart LR
    Client[Payment Service :8443<br/>mTLS client] -->|HTTPS + client certificate| Account[Account Service :8444<br/>mTLS server]
    CA[Local Lab CA] -. signs .-> ClientCert[Payment client certificate]
    CA -. signs .-> ServerCert[Account server certificate]
    ClientCert -. presented during handshake .-> Account
    ServerCert -. verified by client truststore .-> Client
```

The lab uses a local CA and PKCS12 keystores. The account service requests and requires a client certificate. The payment service trusts the lab CA and presents its client certificate.

## Project structure

```text
service-discovery-08-service-to-service-mtls/
├── account-service/
├── payment-service/
├── certs/
│   ├── generate-certs.ps1
│   └── README.md
├── docs/
│   ├── mtls-flow.md
│   └── production-pki.md
├── README.md
├── LICENSE
└── .gitignore
```

This is a focused two-service mTLS lab. It intentionally omits Eureka and API Gateway so the TLS handshake is easy to isolate and inspect. Earlier sections cover discovery and gateway routing.

## Prerequisites

- JDK 21
- Maven 3.9+
- PowerShell
- JDK `keytool` available on PATH (included with a JDK)

## 1. Generate lab certificates

From the extracted project root, run:

```powershell
.\certs\generate-certs.ps1
```

The script creates:
- `certs/ca/ca.crt` and `ca.p12`
- `certs/account-server.p12`
- `certs/payment-client.p12`
- `certs/truststore.p12`

All passwords and certificates are for local development only. The script uses a self-signed lab CA and short-lived example validity. Do not use these artifacts in production.

## 2. Start Account Service (mTLS server)

```powershell
cd account-service
mvn spring-boot:run
```

It listens on HTTPS port `8444` and requires a trusted client certificate.

## 3. Start Payment Service (mTLS client)

Open another terminal:

```powershell
cd payment-service
mvn spring-boot:run
```

The payment service calls the account service over HTTPS and presents its client certificate.

## 4. Test the call

```powershell
curl.exe -k https://localhost:8444/api/accounts/ACC-1001
```

The `-k` option skips server certificate verification and is included only for a quick local diagnostic. It does not present a client certificate, so the server should reject the request because mTLS requires a client certificate.

The normal end-to-end demonstration is performed by the Payment Service:

```powershell
curl.exe http://localhost:8082/api/payments/PAY-MTLS-1001/account
```

Expected: JSON containing account information returned through the mTLS call. The payment service exposes a local HTTP endpoint for the exercise; its outbound call to Account Service is HTTPS with mutual certificate authentication.

## How the handshake works

1. Payment Service connects to Account Service over TLS.
2. Account Service presents its server certificate.
3. Payment Service validates the server certificate against its truststore.
4. Account Service requests a client certificate.
5. Payment Service presents its client certificate.
6. Account Service validates the client certificate against its truststore.
7. The TLS handshake completes only if both sides trust the relevant certificates.
8. HTTP request/response data travels through the encrypted TLS connection.

## Configuration highlights

Account Service:
- `server.ssl.enabled=true`
- PKCS12 server keystore
- `server.ssl.client-auth=need`
- Truststore containing the lab CA

Payment Service:
- Configured `RestClient` with an SSL context built from its client keystore and truststore
- Client certificate presented during the HTTPS connection
- Server certificate validated against the lab CA

## Production considerations

- Use enterprise internal PKI or an approved workload identity system; do not create ad hoc production CAs.
- Store private keys in Vault/HSM or a managed key service. Restrict export and access.
- Automate issuance, renewal, revocation and rotation. Monitor certificate expiry.
- Validate SAN/service identity, not merely whether a certificate chains to a trusted CA.
- Use short-lived certificates where operationally practical.
- Define trust boundaries, CA hierarchy, ownership and incident procedures.
- mTLS proves possession of a trusted workload certificate; it does not automatically grant business permissions.
- Continue to validate OAuth2/JWT claims and business authorization where required.
- For Kubernetes/OpenShift, consider approved service-mesh or platform workload-identity capabilities if they fit the organization's standards.

## Important note about the local lab

The PowerShell script writes local keystore files into the project `certs/generated` directory. These generated files are ignored by Git. The private key files and passwords are not suitable for production. The Account Service HTTPS endpoint is deliberately separate from the previous gateway examples to make mTLS behavior explicit.

## Build

Run from each application directory:

```powershell
mvn clean test
```

## Git commit

From the `service-discovery` repository root:

```powershell
git add .
git commit -m "feat: demonstrate mutual TLS between backend services"
```

## Next

Add service discovery back into the secure communication flow, then explore certificate rotation, health checks and production observability.
