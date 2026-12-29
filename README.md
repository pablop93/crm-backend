# B2B CRM

Backend for a B2B CRM that lets a sales team manage customers (companies), their contacts (people), sales opportunities through a pipeline, and an activity history.

> **Status:** work in progress. Currently building the backend MVP.

## Tech stack

- Java 21, Spring Boot 4.1
- Spring Web, Spring Security (JWT), Validation
- Spring Data JPA (Hibernate) + PostgreSQL 16, managed with Flyway migrations
- Spring Data MongoDB (MongoDB 7) for activities and audit events
- springdoc-openapi (Swagger UI), Actuator
- Maven, Docker Compose, Testcontainers, JUnit Jupiter, Mockito

## Architecture

Modular monolith with a hexagonal architecture per module (`domain` / `application` / `infrastructure`). Modules communicate only through ports (interfaces).

## Getting started

### Prerequisites

- JDK 21
- Docker Desktop

### Run locally

1. Create your environment file from the template and adjust the values if needed:

   ```powershell
   Copy-Item .env.example .env
   ```

2. Start PostgreSQL and MongoDB:

   ```powershell
   docker compose up -d
   ```

3. Start the application:

   ```powershell
   ./mvnw spring-boot:run
   ```

### Useful URLs

| Resource | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI spec | http://localhost:8080/v3/api-docs |
| Health check | http://localhost:8080/actuator/health |

### Run the tests

Docker must be running, since integration tests use Testcontainers:

```powershell
./mvnw clean verify
```

## Future improvements

- Email campaigns
- Calendar integration
- Invoicing