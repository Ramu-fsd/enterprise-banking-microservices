# Troubleshooting

## Gateway starts but route returns 503
- Confirm the corresponding backend service is running.
- Check ports 8081 and 8082.
- Call the backend directly before testing through the gateway.
- Verify `services.*.base-url` in gateway `application.yml`.

## Gateway returns 404
- Confirm the incoming path matches `/api/accounts/**` or `/api/customers/**`.
- Confirm `StripPrefix=1` leaves `/accounts/...` or `/customers/...`.
- Check controller `@RequestMapping` values.

## Port already in use
Find the process:

```powershell
netstat -ano | findstr :8080
```

Then identify it:

```powershell
tasklist /FI "PID eq <PID>"
```

Stop only the process you have identified and intend to stop.

## Maven cannot resolve Spring Cloud dependencies
- Check network/proxy settings and Maven Central access.
- Run `mvn -U clean package`.
- Confirm the Java version with `java -version`.
- Keep the Spring Boot and Spring Cloud release train versions compatible.
