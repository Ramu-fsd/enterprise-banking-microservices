# Decompose by business capability

## 1. What is a business capability?

A business capability describes what an organization does to create value. It is more stable than the software implementation or organizational chart.

For a bank, examples include:
- Customer onboarding and profile management.
- Account servicing.
- Payment initiation and execution.
- Ledger posting and financial record keeping.
- Fraud detection and case management.
- Notifications and customer communications.

A service boundary should align with a cohesive business responsibility and the data required to perform it.

## 2. Avoid technical-layer decomposition

A poor decomposition creates separate services for controllers, business services, repositories and database access. A payment request then crosses multiple network calls just to complete one business operation.

Prefer business-aligned boundaries: Payment owns payment lifecycle behavior; Account owns account status and account-specific rules; Ledger owns financial posting records.

## 3. Candidate boundary signals

Look for:
- Business rules that change together.
- Data that has one clear authoritative owner.
- A distinct business vocabulary.
- A cohesive workflow or capability.
- Different scaling, availability or security needs.
- A team that can own delivery and operations.

No single signal is sufficient. Validate boundaries with domain experts and real change scenarios.

## 4. Warning signs

- Services are split by database table or Java package.
- One business operation requires many synchronous hops.
- Multiple services write the same tables.
- A service cannot be deployed without coordinating every other service.
- Service names describe technical components rather than business responsibilities.

## 5. Decomposition is iterative

Start with a modular monolith when boundaries are uncertain. Enforce module APIs and ownership. Extract a capability only when there is a measurable benefit and the team can operate the distributed boundary.
