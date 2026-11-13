# Capacity planning and latency budget

## Little's Law

A useful approximation is:

`Concurrency (L) = Throughput (λ) × Average response time (W)`

For example, 200 requests/second with 0.25 seconds average response time implies roughly 50 requests in flight on average. This is an estimate, not a direct thread-count recommendation.

## Latency budget

Allocate the end-to-end objective across:
- client and network;
- WAF / load balancer;
- gateway processing and authentication;
- downstream service;
- database/cache;
- response serialization and network return.

Measure each hop. A gateway timeout should leave enough budget for the client to receive a useful response.

## Test plan

1. Define representative read/write traffic mix and payload sizes.
2. Establish baseline with a warm application and realistic dependencies.
3. Ramp traffic gradually; record throughput, p50/p95/p99 and errors.
4. Test sustained load and short bursts separately.
5. Repeat with one downstream dependency slowed or unavailable.
6. Test gateway replica loss and rolling deployment.
7. Record CPU, memory, GC, event-loop utilization, connection pools and network.
8. Identify the first saturated component before tuning.

## Capacity model

Estimate peak traffic, growth headroom and failure-mode capacity. Design for the remaining zones/replicas to absorb load after a zone or instance failure. Avoid assuming all replicas can run at their normal utilization during an outage.
