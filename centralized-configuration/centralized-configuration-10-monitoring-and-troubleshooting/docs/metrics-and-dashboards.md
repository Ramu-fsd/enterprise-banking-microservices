# Metrics and dashboards

The `micrometer-registry-prometheus` dependency exposes application metrics at `/actuator/prometheus`.

Useful metric families to explore:
- `http_server_requests_seconds_*`: request count, latency distribution, and status.
- `jvm_memory_used_bytes`: JVM memory by area.
- `jvm_gc_pause_seconds_*`: garbage-collection pause behavior.
- `process_cpu_usage` and `system_cpu_usage`: process/system CPU.
- `tomcat_sessions_*` where applicable.

Example PromQL ideas:
```promql
sum(rate(http_server_requests_seconds_count[5m]))
```
```promql
histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket[5m])))
```
```promql
jvm_memory_used_bytes
```

Create dashboards for request rate, p95 latency, 5xx rate, JVM heap, GC pauses, CPU, and Config Server dependency errors. Use bounded labels and avoid identifiers that create high cardinality.
