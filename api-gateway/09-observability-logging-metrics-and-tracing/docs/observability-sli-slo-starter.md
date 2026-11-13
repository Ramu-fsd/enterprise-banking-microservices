# Observability, SLIs and SLOs starter

## Three pillars

- Logs: discrete events with timestamp, severity and context.
- Metrics: numeric time series aggregated over time.
- Traces: spans showing a request's path across components.

Use all three together. Metrics identify that a problem exists, traces help locate the slow/erroring dependency, and logs provide event-level detail.

## Example API SLIs

| SLI | Measurement |
|---|---|
| Availability | successful eligible requests / total eligible requests |
| Latency | proportion of eligible requests completed within the target |
| Error rate | eligible 5xx responses / eligible requests |
| Saturation | resource pressure such as CPU, memory, connection pool usage |

Illustrative SLOs must be agreed with product and operations teams; do not copy example thresholds into production without traffic and business analysis.

## Metric hygiene

- Prefer bounded labels: application, route template, method, status class.
- Avoid account IDs, customer IDs, transaction IDs, raw URLs and arbitrary headers as metric labels.
- Use histograms for latency distribution and calculate quantiles from buckets where configured.
- Monitor scrape failures and missing time series.

## Trace hygiene

- Propagate W3C trace context across HTTP and messaging.
- Use sampling based on traffic volume, criticality and cost.
- Never put secrets or sensitive customer data in span attributes.
- Correlation IDs are useful log fields but do not replace trace/span IDs.
