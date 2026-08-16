# Backend

Spring Boot 3 backend for FrenchMentor AI.

## Phase 0 Scope

Implemented in Phase 0:

1. Maven project skeleton.
2. Spring Boot application entry point.
3. Unified API response wrapper.
4. Global exception handler.
5. Public health API: `GET /api/v1/health`.
6. Actuator health endpoint.
7. PostgreSQL, Redis, Flyway, and PGVector configuration.
8. Docker image using Java 21 through `maven:3.9.9-eclipse-temurin-21`.

## Phase 1 Scope

Implemented in Phase 1:

1. User persistence with `users` Flyway migration.
2. BCrypt password hashing.
3. Stateless JWT authentication.
4. Auth APIs:
   - `POST /api/v1/auth/register`
   - `POST /api/v1/auth/login`
   - `POST /api/v1/auth/logout`
   - `GET /api/v1/auth/me`
5. Protected API behavior returns `UNAUTHORIZED` without a valid bearer token.

JWT configuration uses `JWT_SECRET` and `JWT_EXPIRATION_SECONDS`.

## Phase 2 Scope

Implemented in Phase 2:

1. Course schema through `V3__course_schema.sql`.
2. Demo course seed data for local and Docker Compose verification.
3. Read-only authenticated course APIs:
   - `GET /api/v1/courses`
   - `GET /api/v1/courses/{id}`
   - `GET /api/v1/courses/{id}/chapters`
   - `GET /api/v1/chapters/{id}`
4. Course, chapter, and knowledge point integration tests.

## Run

Requires Maven and Java 21 target runtime.

```bash
mvn spring-boot:run
```

From repository root:

```bash
cd backend
mvn test
```

Docker Compose starts this service through:

```bash
docker compose -f infra/docker-compose.yml --env-file .env.example up -d --build
```
