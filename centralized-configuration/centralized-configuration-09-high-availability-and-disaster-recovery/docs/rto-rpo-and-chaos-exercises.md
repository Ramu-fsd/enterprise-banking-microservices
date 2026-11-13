# RTO, RPO, and resilience exercises

RTO is the target time to restore a service. RPO is the maximum acceptable data loss measured in time. Actual objectives must be agreed with business, operations, security, and risk stakeholders.

## Example interview scenario
A Config Server node fails during peak payment traffic:
- Load balancer removes the unhealthy node.
- Existing payment instances continue using already-loaded configuration.
- New instances may be unable to start if Config Server is mandatory and all replicas are down.
- Operations verifies Git/Vault dependency health and restores replica capacity.
- Monitor startup failures, config fetch latency, and payment API SLOs.

## Exercises
1. Stop Config Server A and verify requests through a load balancer would continue to B (the local lab has no load balancer; simulate by querying B directly).
2. Make the Git repository temporarily unavailable and observe server/client behavior.
3. Restore the Git repository and verify config resolution.
4. Create a backup/mirror and rehearse recovery.
5. Document RTO/RPO assumptions and evidence from each exercise.
