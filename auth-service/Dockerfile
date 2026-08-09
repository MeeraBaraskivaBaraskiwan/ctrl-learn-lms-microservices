
# 1) Use a slim JDK base
FROM eclipse-temurin:21-jdk-alpine

# 2) Set workdir
WORKDIR /app

# 3) Copy Maven wrapper & pom, then download deps
COPY mvnw .
COPY .mvn/ .mvn/
COPY pom.xml .
RUN chmod +x mvnw && \
    ./mvnw dependency:go-offline -B

# 4) Copy source & build
COPY src ./src
RUN ./mvnw clean package -DskipTests -B

# 5) Expose the port matching application.properties
EXPOSE 8085

# 6) Run the jar
ENTRYPOINT ["java","-jar","target/auth-service-0.0.1-SNAPSHOT.jar"]
