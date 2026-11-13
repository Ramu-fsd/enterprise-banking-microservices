FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/cluster-account-service-1.0.0.jar app.jar
EXPOSE 8080
USER 1001
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75.0","-Djava.io.tmpdir=/tmp","-jar","/app/app.jar"]
