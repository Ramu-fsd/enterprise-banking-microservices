# Security Policy

## Scope

This repository is an educational collection of microservices examples. It is not a production banking platform and must not be used with real customer data or production credentials without an independent security review and appropriate engineering controls.

## Reporting a vulnerability

Please do not publish exploitable details or sensitive information in a public issue.

For a suspected security vulnerability in this repository, contact the repository maintainer through the contact details available on the maintainer's GitHub profile. Include:

- A concise description of the issue.
- The affected folder, application, or version.
- Steps to reproduce, where safe to provide.
- Potential impact and any suggested mitigation.

Do not include passwords, access tokens, private keys, customer information, or other secrets in a report.

## Safe-use expectations

- Use synthetic data in examples and tests.
- Keep credentials in local environment variables or an approved secrets manager.
- Commit only placeholder configuration such as `.env.example`.
- Do not commit private keys, certificates, keystores, truststores, or real secrets.
- Validate authentication, authorization, input handling, and dependency security before adapting examples for production.
