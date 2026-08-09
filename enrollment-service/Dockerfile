# enrollment-service/Dockerfile
FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY target/enrollment-service-0.0.1-SNAPSHOT.jar enrollment-service.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "enrollment-service.jar"]
