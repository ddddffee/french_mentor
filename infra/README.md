# Infra

Infrastructure configuration for local development.

## Services

`infra/docker-compose.yml` defines:

1. PostgreSQL with PGVector.
2. Redis.
3. Backend.
4. Frontend.

## Run

From the repository root:

```bash
docker compose -f infra/docker-compose.yml --env-file .env.example up -d --build
```

Docker is required for this command. Phase 0 has been verified with PostgreSQL, Redis, Backend, and Frontend all starting through Compose.
