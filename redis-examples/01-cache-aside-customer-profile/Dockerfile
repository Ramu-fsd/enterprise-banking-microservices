FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/cache-aside-customer-profile-1.0.0.jar app.jar
EXPOSE 8091
ENTRYPOINT ["java","-jar","app.jar"]
