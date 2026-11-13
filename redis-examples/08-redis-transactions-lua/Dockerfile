FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/redis-transactions-lua-1.0.0.jar app.jar
EXPOSE 8098
ENTRYPOINT ["java", "-jar", "app.jar"]
