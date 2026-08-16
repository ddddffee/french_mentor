# AGENTS.md

This file defines how Codex should work in the FrenchMentor AI repository.

## Principles

1. Work one phase at a time.
2. Read the relevant docs before editing code.
3. Protect user changes. Do not revert unrelated work.
4. Keep implementation aligned with the current phase scope.
5. Do not hardcode secrets, API keys, tokens, or passwords.
6. Prefer real implementations over placeholders.
7. Run available tests and builds before reporting completion.

## Required Reading Before Each Phase

1. `AGENTS.md`
2. `README.md`
3. `.env.example`
4. `docs/17-开发阶段计划.md`
5. `docs/99-设计一致性检查.md`
6. Current phase related design docs
7. Existing code in affected modules

## Execution Protocol

For each phase:

1. Audit repository state.
2. Compare docs, phase plan, existing implementation, and tests.
3. Produce an implementation plan.
4. Implement only the current phase.
5. Run applicable validation commands.
6. Sync docs with verified implementation.
7. Report created files, modified files, tests, risks, and next step.

## Phase Completion Gate

A phase is complete only when:

1. Planned code is implemented.
2. Database changes are represented as migrations when applicable.
3. API and frontend changes are verified when applicable.
4. Build and tests pass, or any blocked command is reported with exact cause.
5. The smallest demo path for the phase is documented.
6. Docs reflect the actual implementation.

## Current Project Stack

Backend:

1. Java 21 target
2. Spring Boot 3
3. Maven
4. PostgreSQL + PGVector
5. Redis
6. Flyway
7. LangChain4j + Qwen in later phases

Frontend:

1. React
2. TypeScript
3. Vite
4. React Router
5. TanStack Query
6. Zustand

Infrastructure:

1. Docker Compose
2. PostgreSQL with PGVector
3. Redis

