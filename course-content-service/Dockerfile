# Use a slim OpenJDK 21 image
FROM eclipse-temurin:21-jdk-alpine

# create & switch to /app
WORKDIR /app

# copy everything & build
COPY . .
RUN chmod +x mvnw \
 && ./mvnw clean package -DskipTests

# expose the port your app runs on
EXPOSE 8084

# run the fat jar that Spring Boot produced
ENTRYPOINT ["java","-jar","target/course-content-service-0.0.1-SNAPSHOT.jar"]
