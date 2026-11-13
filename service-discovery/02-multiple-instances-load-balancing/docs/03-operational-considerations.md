# Operational considerations

- Monitor registered instance count and registration churn.
- Confirm that instances advertise reachable addresses from the caller's network.
- Understand heartbeat, lease expiration, registry fetch and local cache timing.
- Avoid treating a registry entry as proof that the application can successfully serve every request.
- Configure timeouts and resilience independently of service discovery.
- Test behavior when one instance is stopped or becomes unreachable.
- In Kubernetes/OpenShift, compare platform Service DNS and endpoint discovery before introducing Eureka.
