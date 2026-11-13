# Exercises — Kafka Connect and Kafka Streams

## Exercise 1: Connect fundamentals
1. Explain worker, connector and task.
2. Compare source and sink connectors.
3. When would you select distributed mode?
4. What internal topics and operational settings should be planned for a distributed cluster?

## Exercise 2: SMT decision
For each requirement, decide whether an SMT is appropriate:
- Rename a field.
- Route a record based on a header.
- Join a payment with customer risk data.
- Calculate a five-minute rolling total.
Explain why complex stateful operations belong elsewhere.

## Exercise 3: KStream and KTable
Model `payment-events` and `account-status`:
1. Which should be a KStream and which should be a KTable?
2. What key would you use?
3. How would a payment event be enriched with the latest account status?
4. What happens when account status changes?

## Exercise 4: Windowing
Design a five-minute payment velocity calculation per account:
- Choose event-time semantics.
- Select tumbling or hopping windows.
- Define grace period for late events.
- Decide how reversals and duplicate payment events are handled.
- Explain the impact of a hot account key.

## Exercise 5: Architecture selection
Choose Connect, Streams or a Spring Boot consumer/producer service:
1. Database CDC to Kafka.
2. Kafka topic to object storage.
3. Real-time keyed aggregation.
4. Payment workflow that calls a third-party gateway.
5. Lightweight field rename.

## Exercise 6: Production operations
Prepare a runbook for:
- Connector task failure.
- Source database log retention risk.
- Sink destination outage.
- Streams state restoration delay.
- Rebalance storm and rising consumer lag.

Do not connect exercises to production databases or use real customer data.
