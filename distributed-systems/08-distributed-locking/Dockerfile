FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/distributed-locking-1.0.0.jar app.jar
EXPOSE 8089
ENTRYPOINT ["java","-jar","app.jar"]
