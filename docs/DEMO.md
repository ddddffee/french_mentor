# Demo Guide

This guide describes the verified FrenchMentor AI demo path for a local Docker Compose environment.

## Start

```powershell
docker compose -f infra/docker-compose.yml --env-file .env.example up -d --build
.\scripts\deploy-smoke-test.ps1
```

Open:

```text
http://localhost:5173
```

If the API is not connected, open `/login` and use `Enter demo workspace`. The frontend will use local mock data for course, tutor, practice, learning-record, and read-only admin displays when `VITE_ENABLE_DEMO_FALLBACK=true`.

## Learner Demo

1. Register a learner at `http://localhost:5173/register`.
2. Open `Courses`.
3. Open `French A1 Foundations`.
4. Open a chapter and confirm knowledge points are visible.
5. Use the chapter `AI Tutor` entry.
6. Ask a course-scoped question and confirm the answer includes sources when evidence exists.
7. Open `Agent Practice`.
8. Choose a course and scenario.
9. Send a correct answer and a wrong answer to see state transitions and structured evaluation.
10. Finish the practice session and open the result.
11. Open `Learning Records` and inspect the generated record and mistakes.

## Admin Demo

Public registration creates `LEARNER` users only. For a local admin demo, use a trusted local database promotion:

```powershell
docker exec frenchmentor-postgres psql -U frenchmentor -d frenchmentor -c "update users set role = 'ADMIN' where email = '<registered-email>';"
```

Then open `/admin`, manage courses, add chapters and knowledge points, upload documents, run embedding, and use RAG or Tutor against the uploaded knowledge.

## AI Evaluation Demo

```powershell
.\scripts\run-rag-eval.ps1
.\scripts\run-agent-eval.ps1
```

Current verified mock-provider baseline:

```text
RAG: Recall@5=1.0, Precision@5=0.375, MRR=1.0
Agent: expectedActionAccuracy=1.0, expectedStateAccuracy=1.0
```

These are deterministic local mock-provider metrics, not real Qwen quality claims.

## Deployment Demo

```powershell
docker compose -f infra/docker-compose.yml -f infra/docker-compose.prod.yml --env-file .env.production.example config
docker compose -f infra/docker-compose.yml -f infra/docker-compose.prod.yml --env-file .env.example up -d --build
.\scripts\deploy-smoke-test.ps1
```

For a real deployment, create an untracked env file from `.env.production.example` and replace every placeholder secret.
