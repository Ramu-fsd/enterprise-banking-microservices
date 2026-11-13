# Runbook — Bad Configuration Rollback

1. Stop further promotion or refresh events.
2. Identify affected application, environment, Git commit, and property.
3. Assess business impact, including payments, fraud, limits, and authorization.
4. Revert to the last approved known-good commit or release label.
5. Run CI validation and obtain emergency approvals per policy.
6. Trigger controlled refresh or rollout.
7. Verify effective values through safe application diagnostics and business-level tests.
8. Monitor error rates, latency, and transaction outcomes.
9. Preserve evidence and complete incident/change records.

Never paste secret values into tickets or chat during incident handling.
