# Docker 与部署设计

## 1. 服务

```text
frontend
backend
postgres
redis
```

## 2. Docker Compose

位置：

```text
infra/docker-compose.yml
```

服务要求：

1. PostgreSQL 启用 PGVector。
2. Redis 可连接。
3. Backend 读取环境变量。
4. Frontend 指向 Backend API。

## 3. 环境变量

```text
QWEN_API_KEY=
POSTGRES_DB=frenchmentor
POSTGRES_USER=frenchmentor
POSTGRES_PASSWORD=
REDIS_PASSWORD=
JWT_SECRET=
```

禁止把 API Key 写入代码。

## 4. Health Check

```text
Backend
  ↓
PostgreSQL
  ↓
Redis
  ↓
Qwen
```

## 5. Phase 0 Docker 验收

```text
docker compose up -d
  ↓
PostgreSQL OK
Redis OK
Backend OK
Frontend OK
```

