FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/redis-distributed-locks-1.0.0.jar app.jar
EXPOSE 8095
ENTRYPOINT ["java", "-jar", "app.jar"]
