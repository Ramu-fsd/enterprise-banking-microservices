FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/redis-ttl-cache-invalidation-1.0.0.jar app.jar
EXPOSE 8094
ENTRYPOINT ["java", "-jar", "app.jar"]
