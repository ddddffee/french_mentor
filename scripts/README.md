# Scripts

Project utility scripts.

## Phase 0

`smoke-test.ps1` verifies the backend health API:

```powershell
.\scripts\smoke-test.ps1
```

## Phase 10

`api-smoke-test.ps1` verifies a running Docker Compose stack through real HTTP calls:

```powershell
.\scripts\api-smoke-test.ps1
```

It covers Health, Auth, Course, Admin, Knowledge Base, RAG, Tutor, Practice, Learning, and frontend SPA routes.

`test-all.ps1` runs the local core verification suite:

```powershell
.\scripts\test-all.ps1
```

It executes backend Maven tests in Docker, frontend lint, frontend production build, Docker Compose startup, health smoke, and API smoke.

Useful options:

```powershell
.\scripts\test-all.ps1 -SkipDockerBuild
.\scripts\test-all.ps1 -SkipApiSmoke
```

Note: `api-smoke-test.ps1` promotes a fresh local test user to `ADMIN` through the Compose PostgreSQL container because public registration intentionally creates `LEARNER` users only.

## Phase 11

Run RAG retrieval evaluation:

```powershell
.\scripts\run-rag-eval.ps1
```

Run Agent expected-action evaluation:

```powershell
.\scripts\run-agent-eval.ps1
```

Both scripts write latest results under `experiments/rag/latest` and `experiments/agent/latest`.

## Phase 12

Optimization experiments can write named result directories:

```powershell
.\scripts\run-rag-eval.ps1 -RunName phase-12-topk3 -TopK 3 -SimilarityThreshold 0.1
.\scripts\run-agent-eval.ps1 -RunName phase-12-baseline
```

Named runs are written under `experiments/rag/<RunName>` and `experiments/agent/<RunName>`.

## Phase 13

`deploy-smoke-test.ps1` verifies a running deployment:

```powershell
.\scripts\deploy-smoke-test.ps1
```

It checks backend health, actuator health, frontend static serving, an admin SPA route, and the frontend `/api` proxy.

## Phase 14

Final demo documentation uses the existing scripts:

```powershell
.\scripts\test-all.ps1
.\scripts\deploy-smoke-test.ps1
.\scripts\run-rag-eval.ps1
.\scripts\run-agent-eval.ps1
```

See `docs/DEMO.md` and `docs/最终验收报告.md`.
