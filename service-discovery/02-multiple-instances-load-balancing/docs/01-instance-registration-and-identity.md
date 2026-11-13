# Instance registration and identity

A service application may have several running instances. All instances advertise the same logical application name, while each registration must distinguish the individual instance.

This example sets:
- `spring.application.name=customer-service`
- `eureka.instance.instance-id=${spring.application.name}:${server.port}`

The two local instances therefore register as distinct instances under the same application name. A stable and unique instance identity is important when diagnosing registration and instance lifecycle behavior.
