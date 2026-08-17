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

Final verified status: Phase 0-14 completed. Backend tests, frontend lint/build, Docker Compose startup, health smoke, API smoke, AI evaluation scripts, optimization records, production simulation config, deployment smoke, and final demo documentation have been verified.

当前状态：Phase 0-10 已完成并验证通过。后端测试、前端 lint/build、health API、Flyway PGVector/Tutor 迁移、RAG/Tutor/Admin API smoke test、统一测试脚本和 full Docker Compose startup 均已通过。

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

Start local stack:

```powershell
docker compose -f infra/docker-compose.yml --env-file .env.example up -d --build
```

Run full core verification:

```powershell
.\scripts\test-all.ps1
```

Run deployment smoke:

```powershell
.\scripts\deploy-smoke-test.ps1
```

Run AI evaluation:

```powershell
.\scripts\run-rag-eval.ps1
.\scripts\run-agent-eval.ps1
```

Final demo and acceptance docs:

```text
docs/DEMO.md
docs/ROADMAP.md
docs/最终验收报告.md
```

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

## Phase 3 Knowledge Base Status

Current verified status: `PASS`.

Implemented:

1. `documents` and `document_chunks` schema migration.
2. Markdown, TXT, and PDF parsing.
3. Text normalization and chunking with `chunkSize=800` and `chunkOverlap=120`.
4. Document metadata with `courseId`, `chapterId`, `documentId`, `page`, `section`, and `language`.
5. Admin document APIs for upload, list, status, delete, and reprocess.
6. Frontend `/admin/documents` page for upload, status, chunk counts, reprocess, and delete.

Minimum demo path:

```text
Register or login
Open http://localhost:5173/admin/documents
Select a course and optional chapter
Upload a Markdown, TXT, or PDF file
Confirm status COMPLETED and chunk count > 0
Click Reprocess and confirm status remains COMPLETED
```

AI status:

```text
Phase 3 does not call embedding or chat models.
Embedding and vector retrieval start in Phase 4.
```

## Phase 4 RAG Status

Current verified status: `PASS`.

Implemented:

1. `document_chunks.embedding` is constrained to `vector(1024)` with PGVector HNSW cosine index.
2. Chunk embedding metadata: `embedding_status` and `embedding_model`.
3. Configurable embedding provider: local deterministic `mock` by default, Qwen-compatible embedding via `EMBEDDING_PROVIDER=qwen`.
4. Admin embed API: `POST /api/v1/admin/documents/{id}/embed`.
5. RAG search API: `POST /api/v1/rag/search`.
6. Retrieval uses `courseId` and optional `chapterId` metadata filter, `topK`, and `similarityThreshold`.
7. Search responses return `chunks`, `sources`, `similarity`, and `noEvidence`.
8. Frontend `/admin/documents` shows embedded chunk counts and provides an Embed action.

Minimum demo path:

```text
Register or login
Open http://localhost:5173/admin/documents
Upload a Markdown, TXT, or PDF file
Click Embed and confirm embedded count matches chunk count
POST /api/v1/rag/search with courseId, optional chapterId, and a question
Confirm sources are returned, or noEvidence=true when below threshold
```

API smoke path:

```text
POST /api/v1/admin/documents/{id}/embed with Bearer token -> embeddedChunkCount
POST /api/v1/rag/search with Bearer token -> chunks + sources + noEvidence
```

## Phase 5 AI Tutor Status

Current verified status: `PASS`.

Implemented:

1. `conversations` and `messages` schema migration.
2. Authenticated Tutor APIs for creating conversation, fetching history, and sending messages.
3. Chat model abstraction with local deterministic mock by default and Qwen-compatible chat provider by configuration.
4. Tutor responses use RAG retrieval and return source citations.
5. No-evidence answers avoid unsupported course claims.
6. Frontend `/tutor?courseId=&chapterId=` page with message list, input, loading/error states, and source citations.
7. Chapter detail page links into AI Tutor with course and chapter context.

Minimum demo path:

```text
Register or login
Upload and embed a document in /admin/documents
Open a chapter and click Open Tutor
Ask a question covered by the embedded document
Confirm the answer and source citations are shown
Ask an unrelated question and confirm the answer says course evidence is missing
```

API smoke path:

```text
POST /api/v1/tutor/conversations -> conversation id
POST /api/v1/tutor/conversations/{id}/messages -> answer + sources + noEvidence
GET /api/v1/tutor/conversations/{id} -> persisted message history
```

## Phase 6 Agent Practice Status

Current verified status: `PASS`.

Implemented:

1. `practice_sessions`, `practice_messages`, and `evaluations` schema migration.
2. Authenticated scenario, practice session, message, and finish APIs.
3. Explicit server-side state machine for `WAIT_USER`, `HINT`, `DETAILED_HINT`, `SHOW_ANSWER`, and `COMPLETED`.
4. Evaluation persistence with score, feedback, errors, knowledge points, next action, and hint level.
5. Redis best-effort state cache with PostgreSQL as recovery source of truth.
6. Frontend `/scenarios?courseId=&chapterId=` and `/practice/:sessionId` pages.

Minimum demo path:

```text
Register or login
Open a chapter and click Choose Scenario
Start Introductions
Submit an incorrect answer three times and confirm HINT -> DETAILED_HINT -> SHOW_ANSWER
Submit correct answers and confirm the session reaches COMPLETED
```

API smoke path:

```text
GET /api/v1/scenarios -> available scenarios
POST /api/v1/practice-sessions -> state WAIT_USER + agent prompt
POST /api/v1/practice-sessions/{id}/messages -> evaluation + next state
GET /api/v1/practice-sessions/{id} -> persisted messages and evaluations
POST /api/v1/practice-sessions/{id}/finish -> COMPLETED
```

## Phase 7 Learning Record Status

Current verified status: `PASS`.

Implemented:

1. `learning_records` and `mistakes` schema migration.
2. Practice completion creates an idempotent learning record.
3. Incorrect evaluations generate persisted mistake rows.
4. Authenticated learning APIs for record list, detail, and mistake list.
5. Frontend `/practice/:sessionId/result`, `/learning-records`, and `/learning-records/:id` pages.

Minimum demo path:

```text
Complete an Agent Practice session
Open the result page
Open Learning Records
Open a learning detail page and confirm mistakes are shown
```

API smoke path:

```text
GET /api/v1/learning-records -> current user's records
GET /api/v1/learning-records/{id} -> record detail + mistakes
GET /api/v1/mistakes -> current user's mistakes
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

## Phase 8 Frontend Flow Status

Current verified status: `PASS`.

Implemented:

1. Frontend shell includes a route-level error boundary and `*` not-found page.
2. Home page exposes direct entries for Courses, AI Tutor, Agent Practice, and Learning Records.
3. `/tutor` can be opened from navigation without query parameters; it lets the learner choose a course before creating a tutor conversation.
4. `/scenarios` can be opened from navigation without query parameters; it lets the learner choose a course before starting practice.
5. Existing chapter-scoped links still preserve `courseId` and optional `chapterId`.
6. Expired or invalid tokens continue to clear the auth session through the Axios `401` interceptor and protected routes redirect to `/login`.

Minimum demo path:

```text
Register or login
Home -> Courses -> Course -> Chapter -> Open Tutor
Home -> Agent Practice -> choose course -> start scenario -> finish practice -> View Result
Home -> Records -> learning detail
Open /unknown -> Not Found -> Back to home
```

Validation:

```text
npm run lint -> PASS
npx tsc -b -> PASS
docker compose -f infra/docker-compose.yml build frontend -> PASS
Backend Maven tests in Docker -> PASS
docker compose -f infra/docker-compose.yml up -d --build -> PASS
scripts\smoke-test.ps1 -> PASS
GET http://localhost:5173/ and /tutor -> 200
```

Local note: native Windows `npm run build` passed in the latest Phase 9 verification.

## Phase 9 Admin Status

Current verified status: `PASS`.

Implemented:

1. `/api/v1/admin/**` now requires `ADMIN` role; non-admin users receive `FORBIDDEN`.
2. Admin course APIs cover list, detail, create, update, delete, chapter maintenance, and knowledge point maintenance.
3. Admin deletion guards reject destructive deletes when related chapters, documents, practice sessions, learning records, or mistakes exist.
4. Existing Admin Documents APIs are now protected by the same ADMIN gate.
5. Frontend `/admin`, `/admin/courses`, `/admin/courses/:courseId/edit`, and `/admin/documents` provide admin-only management flows.
6. No database migration was required because the existing course schema already includes the needed fields.

Minimum demo path:

```text
Login as an ADMIN user
Open Home -> Admin -> Courses
Create a course
Open Edit
Create a chapter
Select the chapter and add a knowledge point
Open Admin -> Documents
Upload a document and confirm processing status
Login as a LEARNER and confirm /admin shows Admin access is required
```

API smoke path:

```text
GET /api/v1/admin/courses as LEARNER -> FORBIDDEN
POST /api/v1/admin/courses as ADMIN -> course detail
POST /api/v1/admin/courses/{id}/chapters as ADMIN -> chapter
POST /api/v1/admin/chapters/{id}/knowledge-points as ADMIN -> knowledge point
DELETE /api/v1/admin/courses/{id} with related chapters -> VALIDATION_ERROR
```

Validation:

```text
Backend Maven tests in Docker -> PASS
npm run lint -> PASS
npx tsc -b -> PASS
npm run build -> PASS
docker compose -f infra/docker-compose.yml up -d --build -> PASS
scripts\smoke-test.ps1 -> PASS
GET http://localhost:5173/admin and /admin/courses -> 200
```

## Phase 10 System Testing Status

Current verified status: `PASS`.

Implemented:

1. `scripts/test-all.ps1` provides one-command core verification.
2. `scripts/api-smoke-test.ps1` provides real HTTP smoke coverage for the running Compose stack.
3. API smoke covers Auth, Course, Admin authorization and CRUD, Document upload, Embedding, RAG, Tutor, Practice, Learning Records, Mistakes, and frontend SPA routes.
4. `docs/测试执行记录.md` records the Phase 10 command scope, result, and known limitations.

Minimum demo path:

```text
docker compose -f infra/docker-compose.yml --env-file .env.example up -d --build
.\scripts\api-smoke-test.ps1
```

Full validation:

```powershell
.\scripts\test-all.ps1
```

Verified result:

```text
Backend Maven tests in Docker -> PASS
Frontend lint -> PASS
Frontend production build -> PASS
Docker Compose startup -> PASS
Health smoke test -> PASS
API smoke test -> PASS
```

## Phase 11 AI Evaluation Status

Current verified status: `PASS`.

Implemented:

1. RAG evaluation datasets: `datasets/rag/questions.csv`, `expected_chunks.csv`, and `expected_answers.csv`.
2. Agent evaluation datasets: `datasets/agent/user_replies.csv`, `expected_actions.csv`, and `scenario_cases.json`.
3. RAG evaluation script: `scripts/run-rag-eval.ps1`.
4. Agent evaluation script: `scripts/run-agent-eval.ps1`.
5. Experiment outputs under `experiments/rag/latest` and `experiments/agent/latest`.

Verified baseline:

```text
RAG mock baseline: Recall@5=1.0, Precision@5=0.375, MRR=1.0, questionCount=2
Agent mock baseline: expectedActionAccuracy=1.0, expectedStateAccuracy=1.0, caseCount=4
```

Minimum demo path:

```powershell
.\scripts\run-rag-eval.ps1
.\scripts\run-agent-eval.ps1
```

Limitation: Phase 11 metrics are deterministic local mock-provider baselines. They do not claim real Qwen model quality.

## Phase 12 Optimization Status

Current verified status: `PASS`.

Phase 12 added named AI evaluation runs for parameter experiments and recorded the optimization decision in `docs/优化记录.md`.

Verified results:

```text
RAG baseline latest: TopK=5, threshold=0.1, Recall@K=1.0, Precision@K=0.375, MRR=1.0
RAG phase-12-topk3: TopK=3, threshold=0.1, Recall@K=1.0, Precision@K=0.3333333333333333, MRR=1.0
Agent phase-12-baseline: expectedActionAccuracy=1.0, expectedStateAccuracy=1.0
```

Runtime RAG defaults remain unchanged because the candidate TopK=3 experiment did not improve the measured baseline.

## Phase 13 Docker / Deployment Status

Current verified status: `PASS`.

Implemented:

1. Production simulation overlay: `infra/docker-compose.prod.yml`.
2. Production environment template: `.env.production.example`.
3. Deployment smoke script: `scripts/deploy-smoke-test.ps1`.
4. Deployment instructions in `infra/README.md`.

Verified commands:

```powershell
docker compose -f infra/docker-compose.yml -f infra/docker-compose.prod.yml --env-file .env.production.example config
docker compose -f infra/docker-compose.yml -f infra/docker-compose.prod.yml --env-file .env.example up -d --build
.\scripts\deploy-smoke-test.ps1
```

Result:

```text
PostgreSQL healthy
Redis healthy
Backend healthy
Frontend running
Deploy smoke test PASS
```

`.env.production.example` contains placeholders only. Create a local untracked env file with real secrets before a real deployment.

## Demo Data and Offline Fallback

The local environment includes richer demo seed data through Flyway migration `V9__demo_content_seed.sql`.

Seeded demo content:

1. Four published courses from A1 to B1.
2. Travel, daily-life, cafe, market, transport, and conversation chapters.
3. Knowledge points for speaking, vocabulary, listening, and grammar.
4. Completed demo documents and chunks for knowledge-base/RAG display.

Frontend demo fallback is controlled by:

```text
VITE_ENABLE_DEMO_FALLBACK=true
```

When enabled, network/API connection failures fall back to local mock data for login, courses, chapters, Tutor, Agent Practice, Learning Records, and read-only Admin lists. Backend 401/403/validation errors are still treated as real errors unless the user explicitly enters the demo workspace from the login page.
