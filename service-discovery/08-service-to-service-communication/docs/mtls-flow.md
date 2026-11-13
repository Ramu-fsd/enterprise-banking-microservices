# mTLS handshake and trust model

## TLS compared with mTLS

- In ordinary server-authenticated TLS, the client validates the server certificate.
- In mutual TLS, the server also requests and validates a client certificate.
- Both endpoints authenticate the peer at the transport layer.

## Certificate roles in this lab

| Identity | Keystore | Truststore |
|---|---|---|
| Account Service | `account-server.p12` | `truststore.p12` |
| Payment Service | `payment-client.p12` | `truststore.p12` |

Each keystore contains the endpoint's private key and certificate chain. The truststore contains the lab CA certificate used to validate the peer.

## Security boundary

A valid client certificate means the caller possesses a key associated with a trusted certificate. It does not prove that the caller may debit a specific account, approve a payment, or read a customer's data. Those decisions require application authorization.
