FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/redis-production-observability-1.0.0.jar app.jar
EXPOSE 8099
ENTRYPOINT ["java", "-jar", "app.jar"]
