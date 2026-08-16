# FrenchMentor AI

FrenchMentor AI 是一个面向法语学习者的课程同步 + AI 引导式学习平台。

项目核心链路：

```text
Course Context
  ↓
Knowledge Base
  ↓
RAG
  ↓
AI Tutor
  ↓
Agent Practice
  ↓
Structured Evaluation
  ↓
Learning Record
  ↓
AI Evaluation
```

## Current Status

当前状态：Phase 0 工程初始化已完成并验证通过。后端测试、前端 lint/build、health API、Flyway PGVector 迁移、smoke test 和 full Docker Compose startup 均已通过。

开发前请阅读：

1. `AGENTS.md`
2. `docs/01-需求分析.md`
3. `docs/17-开发阶段计划.md`
4. `docs/99-设计一致性检查.md`

## Planned Stack

Backend:

1. Java 21
2. Spring Boot 3
3. Maven
4. PostgreSQL + PGVector
5. Redis
6. Flyway
7. LangChain4j
8. Qwen

Frontend:

1. React
2. TypeScript
3. Vite
4. React Router
5. TanStack Query
6. Zustand

Infrastructure:

1. Docker Compose
2. PostgreSQL
3. Redis

## Phase 0 Structure

```text
backend/      Spring Boot backend skeleton
frontend/     React + Vite frontend skeleton
infra/        Docker Compose and PostgreSQL initialization
scripts/      Local utility scripts
datasets/     Course, RAG, and Agent datasets
experiments/  RAG and Agent experiment outputs
prompts/      Prompt templates
docs/         Product, architecture, API, testing, and phase docs
```

## Local Commands

## Phase 1 Authentication Status

Current verified status: `PASS`.

Implemented:

1. `users` schema migration with unique `username` and `email`.
2. BCrypt password storage.
3. Stateless JWT auth with `JWT_SECRET` and `JWT_EXPIRATION_SECONDS`.
4. Auth APIs: register, login, logout, and current user.
5. Frontend login/register pages, protected home route, session restore, and logout.

Minimum demo path:

```text
Open http://localhost:5173/register
Register a learner
Confirm the app lands on the protected home page
Refresh the page and confirm the session is restored
Use Logout and confirm the app returns to /login
```

API smoke path:

```text
POST /api/v1/auth/register -> token + user
GET /api/v1/auth/me with Bearer token -> current user without password hash
POST /api/v1/auth/logout with Bearer token -> OK
```

## Phase 2 Course Vertical Slice Status

Current verified status: `PASS`.

Implemented:

1. `courses`, `chapters`, and `knowledge_points` schema migration.
2. Demo seed data: one A1 course, two chapters, and three knowledge points.
3. Authenticated course APIs: course list, course detail, course chapters, and chapter detail.
4. Frontend pages: `/courses`, `/courses/:courseId`, and `/chapters/:chapterId`.
5. Loading, empty, error, and success states for course browsing pages.

Minimum demo path:

```text
Register or login
Open http://localhost:5173/courses
Open French A1 Foundations
Open Greetings and Introductions
Confirm knowledge points are shown
```

API smoke path:

```text
GET /api/v1/courses with Bearer token -> course list
GET /api/v1/courses/{id} with Bearer token -> course + chapters
GET /api/v1/courses/{id}/chapters with Bearer token -> chapters
GET /api/v1/chapters/{id} with Bearer token -> chapter + knowledge points
```

Backend:

```bash
cd backend
mvn test
mvn spring-boot:run
```

Frontend:

```bash
cd frontend
npm install
npm run lint
npm run build
npm run dev
```

Docker:

```bash
docker compose -f infra/docker-compose.yml --env-file .env.example up -d --build
```

Smoke test:

```powershell
.\scripts\smoke-test.ps1
```

## Environment Notes

Phase 0 targets Java 21. The current implementation is configured for Java 21 through Maven, Docker, and Spring Boot settings.

Local verification requires Maven or a Maven Docker image. Docker images for Phase 0 reuse `maven:3.9.9-eclipse-temurin-21` for backend packaging, backend runtime, frontend build, and frontend static serving.
