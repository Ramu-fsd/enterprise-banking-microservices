FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/redis-hashes-customer-session-1.0.0.jar app.jar
EXPOSE 8092
ENTRYPOINT ["java","-jar","app.jar"]
