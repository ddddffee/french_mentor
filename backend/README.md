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

## Phase 3 Scope

Implemented in Phase 3:

1. Knowledge Base schema through `V4__knowledge_base_schema.sql`.
2. Local document storage configured by `DOCUMENT_STORAGE_DIR`.
3. Markdown, TXT, and PDF parsing.
4. Text chunking with `chunkSize=800` and `chunkOverlap=120`.
5. Read/write admin document APIs:
   - `POST /api/v1/admin/documents`
   - `GET /api/v1/admin/documents`
   - `GET /api/v1/admin/documents/{id}/status`
   - `DELETE /api/v1/admin/documents/{id}`
   - `POST /api/v1/admin/documents/{id}/reprocess`
6. Parser, chunking, and admin document API tests.

## Phase 4 Scope

Implemented in Phase 4:

1. RAG vector schema through `V5__document_chunk_vector_index.sql`.
2. `document_chunks.embedding` uses `vector(1024)` with PGVector HNSW cosine index.
3. Chunk embedding metadata: `embedding_status` and `embedding_model`.
4. Embedding abstraction with local mock provider and Qwen-compatible provider.
5. RAG APIs:
   - `POST /api/v1/admin/documents/{id}/embed`
   - `POST /api/v1/rag/search`
6. Retrieval filters by `courseId` and optional `chapterId`.
7. Search responses include chunks, sources, similarity, and `noEvidence`.

Local default uses `EMBEDDING_PROVIDER=mock`. Use `EMBEDDING_PROVIDER=qwen` with `QWEN_API_KEY` to call the configured Qwen-compatible embedding endpoint.

## Phase 5 Scope

Implemented in Phase 5:

1. Tutor schema through `V6__tutor_conversation_schema.sql`.
2. Conversation and message persistence.
3. Chat model abstraction with local mock provider and Qwen-compatible provider.
4. AI Tutor APIs:
   - `POST /api/v1/tutor/conversations`
   - `GET /api/v1/tutor/conversations/{id}`
   - `POST /api/v1/tutor/conversations/{id}/messages`
5. RAG-grounded answer generation with source citations.
6. No-evidence answer strategy when retrieval returns no sources.

Local default uses `CHAT_PROVIDER=mock`. Use `CHAT_PROVIDER=qwen` with `QWEN_API_KEY` to call the configured Qwen-compatible chat endpoint.

## Phase 6 Scope

Implemented in Phase 6:

1. Practice schema through `V7__practice_session_schema.sql`.
2. Practice session, message, and evaluation persistence.
3. Explicit Agent Practice state machine controlled by backend code.
4. Practice APIs:
   - `GET /api/v1/scenarios`
   - `POST /api/v1/practice-sessions`
   - `GET /api/v1/practice-sessions/{id}`
   - `POST /api/v1/practice-sessions/{id}/messages`
   - `POST /api/v1/practice-sessions/{id}/finish`
5. Redis best-effort state cache with PostgreSQL as recovery source of truth.
6. Mock/Qwen-compatible chat abstraction reused for evaluation JSON.

## Phase 7 Scope

Implemented in Phase 7:

1. Learning schema through `V8__learning_record_schema.sql`.
2. Learning record and mistake persistence.
3. Practice finish and completed practice flow create learning records idempotently.
4. Learning APIs:
   - `GET /api/v1/learning-records`
   - `GET /api/v1/learning-records/{id}`
   - `GET /api/v1/mistakes`
5. User data isolation for learning records and mistakes.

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
