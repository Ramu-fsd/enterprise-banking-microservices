FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/redis-streams-consumer-groups-1.0.0.jar app.jar
EXPOSE 8096
ENTRYPOINT ["java", "-jar", "app.jar"]
