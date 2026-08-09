# Ctrl+Learn Microservices


**This project demonstrates a complete microservices built with Spring Boot**, showcasing how to transform a monolithic application into a suite of independently deployable services. You’ll find implementations for user management, course management, enrollment tracking, and content serving—each registered dynamically via Eureka, routed and secured through a Spring Cloud Gateway with JWT, communicating via OpenFeign, and centrally configured and documented.


---


## Table of Contents


1. [Repository Overview](#repository-overview)
2. [Service Breakdown](#service-breakdown)
3. [Key Features & Workflow](#key-features--workflow)
4. [Setup & Prerequisites](#setup--prerequisites)
5. [Local Development](#local-development)
6. [Docker Compose Deployment](#docker-compose-deployment)
7. [Centralized Configuration](#centralized-configuration)
8. [API Documentation](#api-documentation)




---


## Repository Overview


This repository contains eight Spring Boot services and a Docker Compose file:


```
STEP-3-TEAM/
├─ api-gateway-service/
├─ auth-service/
├─ config-service/
├─ course-content-service/
├─ course-service/
├─ discovery-service/
├─ enrollment-service/
├─ user-service/
└─ docker-compose.yml
```


Each service encapsulates a specific domain: users, courses, enrollments, and course content. Supporting services handle service discovery, API routing/security, and centralized configuration.


---


## Service Breakdown


| Service                | Port | Responsibility                          |
| ---------------------- | ---- | --------------------------------------- |
| discovery-service      | 8761 | Eureka registry for all microservices   |
| config-service         | 8888 | Git-backed Spring Cloud Config server   |
| auth-service           | 8081 | Authentication and JWT issuance         |
| api-gateway-service    | 8080 | Central gateway with routing & security |
| user-service           | 8082 | CRUD operations for user entities       |
| course-service         | 8083 | CRUD operations for course entities     |
| enrollment-service     | 8084 | Enrollment logic & inter-service calls  |
| course-content-service | 8085 | Content management for courses          |


---


## Key Features & Workflow


1. **Modular Extraction**: Domain logic migrated from a monolith into four independent services (user, course, enrollment, content).
2. **Service Discovery**: All services auto-register with Eureka, enabling dynamic discovery and removal of hardcoded URLs.
3. **API Gateway & Security**: Gateway routes `/users/**`, `/courses/**`, `/enrollments/**`, `/contents/**` and applies a JWT validation filter—allowing only authenticated requests to reach downstream services.
4. **JWT-Based Auth**: `auth-service` issues tokens upon login; the gateway verifies tokens for protected endpoints.
5. **Inter-Service Communication**: Business logic in `enrollment-service` enriches responses via OpenFeign calls to `user-service` and `course-service`.
6. **Centralized Configuration**: `config-service` serves YAML-based settings for all services from a Git repository, eliminating local `application.yml` duplication.
7. **Swagger Documentation**: Each service publishes OpenAPI docs;


8. **Container Orchestration**: All components packaged into Docker images and launched together via a single `docker-compose.yml`.


---


## Setup & Prerequisites


* **Java 21 JDK**
* **Maven 3.x**
* **Docker & Docker Compose**
* **Git** (for your config repository)
* **IDE** ( VS Code)



---


## Local Development


1. **Build & Run Services**


   ```bash
   ./mvnw clean install
   mvnw spring-boot:run -pl discovery-service,config-service
   mvnw spring-boot:run -pl auth-service,user-service,course-service,enrollment-service,course-content-service
   mvnw spring-boot:run -pl api-gateway-service
   ```
2. **Verify**


   * Eureka UI: [http://localhost:8761](http://localhost:8761)
   * Config Server: [http://localhost:8888](http://localhost:8888)
   * Gateway APIs: [http://localhost:8080/users](http://localhost:8080/users), etc.
    *AUTH2 :[http://localhost:8080/login]
---


## Docker Compose Deployment


```bash
# Build all jars
./mvnw clean install


# Launch full stack
docker-compose up -d --build
```


* **Ports**: 8761 (Eureka), 8888 (Config), 8080 (Gateway), 8081–8085 (services)
* **Status**: `docker-compose ps`
* **Logs**: `docker-compose logs -f`


---


## Centralized Configuration


1. **Git Repo**: Create a repo containing `user-service.yml`, `course-service.yml`, etc.
2. **Enable Config Server**: `config-service` points to your Git URI.
3. **Client Setup**: Each service’s `bootstrap.yml` references `http://config-service:8888`.
4. **Restart Order**: Config → Discovery → Other services
5. **Test**: [http://localhost:8888/user-service/default](http://localhost:8888/user-service/default)


---


## API Documentation


* Each service: `http://localhost:<port>/swagger-ui.html`


[http://localhost:8081/swagger-ui/index.html]
[http://localhost:8082/swagger-ui/index.html]
[http://localhost:8083/swagger-ui/index.html]
[http://localhost:8084/swagger-ui/index.html]
[http://localhost:8085/swagger-ui/index.html]




* Aggregated via gateway: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)









