# Exercises — Schema Registry, Avro and evolution

## Exercise 1: Read the schemas
1. Compare `payment-event-v1.avsc` and `payment-event-v2.avsc`.
2. Identify fields added in V2.
3. Explain why `channel` is nullable and has a null default.
4. Explain what an old V1 record looks like to a V2 reader.

## Exercise 2: Compatibility
1. Explain BACKWARD vs FORWARD using producer and consumer rollout order.
2. When would you select FULL_TRANSITIVE for a long-retained payment event?
3. Propose a change that should fail compatibility validation.
4. Explain why changing `amount` from dollars to cents without changing the field name is dangerous even if the schema type remains unchanged.

## Exercise 3: Architecture
Design a schema governance flow for a payment platform:
- Developer proposes an Avro schema change.
- CI validates syntax and compatibility.
- Reviewers approve semantic changes.
- Registry registers the approved version.
- Producer deploys gradually.
- Consumers are monitored for deserialization failures.

## Exercise 4: Production scenario
A new producer deploys V2 while an older fraud consumer is still running. Describe:
- Which compatibility mode you require.
- How the old consumer handles the new field.
- What tests you run before rollout.
- How you roll back without losing already-published events.

## Exercise 5: Hands-on
If you have a local Schema Registry environment:
1. Register V1 under a test subject.
2. Query the subject's latest version.
3. Attempt to register V2.
4. Change V2 by adding a required field without a default and observe the compatibility result.
5. Repeat with a nullable field and a matching default.

Do not use production credentials or real customer/payment data in local exercises.
