# Observability and debugging

A request may cross an API gateway, several services, a message broker and databases. Local logs alone are insufficient to reconstruct the journey.

## Three pillars

- Logs: structured event records with useful context.
- Metrics: numerical measurements such as request rate, error rate, latency and saturation.
- Traces: correlated spans showing the path and duration across components.

## Recommended correlation fields

- traceId and spanId
- correlationId or requestId
- business reference such as paymentId (avoid exposing sensitive data)
- service name, environment and version
- outcome and error category

## SLI / SLO examples

- Availability: successful eligible requests divided by eligible requests.
- Latency: percentage of requests completed within a defined threshold.
- Freshness: time between event creation and successful consumer processing.
- Consumer lag: distance between produced and consumed offsets.

Set targets based on business impact and measured baselines. Avoid treating every internal metric as a customer-facing SLO.
