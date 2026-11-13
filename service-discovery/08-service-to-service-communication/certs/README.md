# Local certificate generation

Run `.\certs\generate-certs.ps1` from the project root in PowerShell.

The script uses JDK `keytool` to create a local CA and PKCS12 keystores. The CA private key is retained only in the generated lab directory. Do not commit generated credentials or reuse this CA outside the exercise.

Generated files:
- `certs/generated/ca/ca.p12`
- `certs/generated/ca/ca.crt`
- `certs/generated/account-server.p12`
- `certs/generated/payment-client.p12`
- `certs/generated/truststore.p12`

Lab passwords are documented in the script for reproducibility. Replace all credentials and use managed key storage in real environments.
