FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/redis-pubsub-1.0.0.jar app.jar
EXPOSE 8097
ENTRYPOINT ["java", "-jar", "app.jar"]
