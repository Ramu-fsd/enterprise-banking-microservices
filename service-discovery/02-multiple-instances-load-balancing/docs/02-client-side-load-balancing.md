# Client-side load balancing

The Payment Service uses a load-balanced `RestClient.Builder`. Its request targets the logical service name `http://CUSTOMER-SERVICE`, not a fixed host.

Spring Cloud LoadBalancer resolves available instances and chooses one for the request. The selected Customer Service response includes its instance ID and port so that the distribution can be observed.

Do not expect a strict alternating sequence. Selection depends on the load-balancer implementation, available instance list, registry refresh and cache state.
