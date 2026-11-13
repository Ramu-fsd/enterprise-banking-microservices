# Interview questions — multiple instances and load balancing

1. How can two instances share one service name? Each registers under the same application name with a unique instance identity.
2. What does client-side load balancing mean? The calling application selects an instance from discovered service instances.
3. Does load balancing guarantee even traffic distribution? No. It distributes according to the policy and available instances; real traffic can vary.
4. What happens when an instance shuts down? It may be deregistered or later expire from the registry; clients may retain cached information temporarily.
5. Is service discovery a health check? Not by itself. Registration status and application readiness are related but distinct concepts.
6. What if a selected instance is unreachable? The caller needs bounded timeouts and an appropriate resilience strategy; discovery alone does not solve the failed request.
7. How does this compare with Kubernetes Service? Kubernetes provides platform-native endpoint discovery and load balancing; choose the mechanism appropriate to the deployment platform.
