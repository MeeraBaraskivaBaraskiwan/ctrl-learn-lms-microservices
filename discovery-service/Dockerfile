# Use an OpenJDK base image
FROM eclipse-temurin:21-jdk

# Set the working directory
WORKDIR /app

# Copy the jar (will be added later after build)
COPY target/discovery-service-0.0.1-SNAPSHOT.jar discovery-service.jar

# Expose the Eureka port
EXPOSE 8761

# Run the app
ENTRYPOINT ["java", "-jar", "discovery-service.jar"]
