FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/redis-atomic-rate-limiter-1.0.0.jar app.jar
EXPOSE 8093
ENTRYPOINT ["java", "-jar", "app.jar"]
