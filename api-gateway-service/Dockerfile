# api-gateway-service/Dockerfile
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app

# copy and build
COPY . .
RUN ./mvnw clean package -DskipTests

EXPOSE 8080

ENTRYPOINT ["java","-jar","target/api-gateway-service-0.0.1-SNAPSHOT.jar"]
