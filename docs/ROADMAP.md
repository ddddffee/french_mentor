# Roadmap

## Completed

1. Phase 0: Project initialization, Docker Compose skeleton, health checks.
2. Phase 1: Authentication with JWT, learner registration, login, logout, session restore.
3. Phase 2: Course, chapter, and knowledge point browsing vertical slice.
4. Phase 3: Knowledge base upload, parsing, chunking, admin document management.
5. Phase 4: Embeddings, PGVector retrieval, RAG search API.
6. Phase 5: AI Tutor conversations backed by RAG sources.
7. Phase 6: Agent Practice state machine and structured evaluation.
8. Phase 7: Learning records and mistake capture.
9. Phase 8: Frontend integration, direct route handling, app error boundary.
10. Phase 9: Admin course/chapter/knowledge point CRUD and admin authorization.
11. Phase 10: Unified test and API smoke scripts.
12. Phase 11: Executable RAG and Agent evaluation baselines.
13. Phase 12: Data-backed optimization record and named evaluation runs.
14. Phase 13: Docker production simulation and deployment smoke checks.
15. Phase 14: Demo, final README, roadmap, and acceptance documentation.

## Known Boundaries

1. Public registration intentionally creates `LEARNER` accounts only.
2. Admin users are provisioned through trusted local database setup; there is no user-management UI yet.
3. Default local AI providers are deterministic mocks.
4. Qwen integration is environment-variable based and requires real credentials.
5. Evaluation datasets are small baselines and do not represent production model quality.
6. Offline frontend fallback is for demo display only and does not persist business data.

## Future Work

1. Add admin user-management flows with audited role changes.
2. Expand RAG and Agent evaluation datasets before changing production retrieval defaults.
3. Add CI pipeline wiring for the existing `scripts/test-all.ps1` command.
4. Add browser-level frontend tests for critical learner and admin workflows.
5. Add production observability dashboards and structured log shipping.
6. Add backup and restore runbooks for PostgreSQL and uploaded documents.
