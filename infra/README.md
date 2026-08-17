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

## Production Simulation

Create a real production environment file from the template and replace every `replace-with-*` value before use:

```bash
cp .env.production.example .env.production.local
```

Validate the merged Compose configuration:

```bash
docker compose -f infra/docker-compose.yml -f infra/docker-compose.prod.yml --env-file .env.production.local config
```

Start the production simulation:

```bash
docker compose -f infra/docker-compose.yml -f infra/docker-compose.prod.yml --env-file .env.production.local up -d --build
```

For local verification against the existing development volume, this command was also verified with `.env.example`:

```bash
docker compose -f infra/docker-compose.yml -f infra/docker-compose.prod.yml --env-file .env.example up -d --build
```

Run deployment smoke checks:

```powershell
.\scripts\deploy-smoke-test.ps1
```

Stop services without deleting data:

```bash
docker compose -f infra/docker-compose.yml -f infra/docker-compose.prod.yml --env-file .env.production.local down
```

Delete local data volumes only when intentionally resetting the environment:

```bash
docker compose -f infra/docker-compose.yml -f infra/docker-compose.prod.yml --env-file .env.production.local down -v
```

Flyway migrations are executed by the backend on startup. No manual SQL command is required for normal deployment.
