# Service discovery interview questions

1. Why is service discovery needed? Service instances are dynamic; logical names avoid hard-coded instance addresses.
2. What is the difference between service registration and discovery? Registration advertises an instance; discovery resolves a service name to available instances.
3. What is client-side discovery? The caller obtains instances and selects one, commonly through a client-side load balancer.
4. What is Eureka? A service registry and discovery system from the Spring Cloud Netflix ecosystem.
5. What happens when an instance stops? Its registration eventually expires or is removed according to heartbeat and registry behavior; detection is not necessarily instantaneous.
6. Is Eureka strongly consistent? No. Treat registry views as eventually consistent and design callers to tolerate stale or unavailable instances.
7. Do Kubernetes and Eureka solve similar problems? Both can support service discovery, but Kubernetes provides platform-native service DNS and endpoint management. Avoid adding Eureka automatically when the platform already supplies the required capability.
8. What should a production registry include? Availability, security, network design, monitoring, operational procedures and failure testing.
