# Property Resolution Exercise

Given these values:

- `application.yml`: `platform.api.default-page-size: 25`
- `application-prod.yml`: `platform.api.default-page-size: 50`
- Environment variable: `PLATFORM_API_DEFAULT_PAGE_SIZE=75`
- JVM argument: `-Dplatform.api.default-page-size=80`

## Tasks
1. Identify the candidate property sources.
2. Determine the effective value for your exact Spring Boot version and launch mechanism.
3. Explain how you would prove the effective value safely.
4. Explain what changes if the environment variable is removed.
5. Explain how you would prevent an accidental command-line override in production.

Do not assume the answer from this exercise's order alone. Verify with the Spring Boot version used by your application and document the observed precedence.
