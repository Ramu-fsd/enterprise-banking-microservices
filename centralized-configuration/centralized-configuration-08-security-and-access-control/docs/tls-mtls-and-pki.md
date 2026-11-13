# TLS, mTLS, and internal PKI

## TLS
TLS protects confidentiality and integrity in transit and lets the client verify the server certificate. The client truststore must trust the issuing CA.

## Mutual TLS
With mTLS, the client also presents a certificate. The server validates the client certificate chain and maps the authenticated identity to authorization policy. A public browser does not normally hold an internal workload certificate; browser-facing authentication and service-to-service mTLS are separate trust boundaries.

## Internal PKI
An enterprise PKI issues and revokes service certificates, maintains CA hierarchy, and publishes trust material. Define certificate issuance, renewal, expiry alerting, revocation, and emergency replacement processes.

## Spring Boot configuration direction
For server-side TLS, configure the embedded server's SSL key store and trust store. For client-side TLS to Config Server, configure the HTTP client's trust material using the supported Spring Cloud Config Client transport for the selected version. Do not assume that enabling HTTPS on the server automatically enables mTLS.
