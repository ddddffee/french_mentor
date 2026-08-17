# FrenchMentor AI

FrenchMentor AI 是一个面向法语学习者的 AI 学习平台，提供课程学习、知识库检索、AI Tutor 对话、情景练习、学习记录和管理员内容管理能力。

项目已完成包含前后端实现、数据库迁移、RAG 检索、AI 交互、自动化测试、Docker Compose 部署和演示数据。

## 功能

- 用户注册、登录、退出和 JWT 会话恢复
- 法语课程、章节和知识点浏览
- 文档上传、解析、分块和向量化
- PostgreSQL + PGVector 知识库检索
- AI Tutor 学习问答
- 旅行、点餐、租房等情景对话练习
- 学习记录、练习总结和错题展示
- 管理员课程、章节、知识点和文档管理
- 后端 API 未连接时的前端 Mock 演示数据
- Docker Compose 一键启动完整系统

![1786980072386](image/README/1786980072386.png)

![1786980100941](image/README/1786980100941.png)

![1786980131197](image/README/1786980131197.png)

![1786980146298](image/README/1786980146298.png)

## 技术栈

| 模块   | 技术                                                           |
| ------ | -------------------------------------------------------------- |
| 后端   | Java 21、Spring Boot 3、Maven、Spring Security、JWT            |
| 数据库 | PostgreSQL 16、PGVector、Flyway                                |
| 缓存   | Redis 7                                                        |
| AI/RAG | LangChain4j、Qwen、向量检索、Mock Provider                     |
| 前端   | React、TypeScript、Vite、React Router、TanStack Query、Zustand |
| 部署   | Docker、Docker Compose、Nginx                                  |

## 快速启动

### 环境要求

- Docker Desktop
- Docker Compose
- Node.js 20+（前端本地开发需要）
- Java 21（后端本地开发需要）

### 启动完整系统

```powershell
git clone <你的 GitHub 仓库地址>
cd RAG项目
docker compose -f infra/docker-compose.yml --env-file .env.example up -d --build
```

启动后访问：

- 前端：http://localhost:5173
- 后端健康检查：http://localhost:8080/api/v1/health
- 管理后台：http://localhost:5173/admin

查看服务：

```powershell
docker compose -f infra/docker-compose.yml ps
```

停止服务：

```powershell
docker compose -f infra/docker-compose.yml --env-file .env.example down
```

## 登录方式

### Demo 演示模式

打开 http://localhost:5173/login，点击 Enter demo workspace，即可进入演示管理员工作区。

Demo 管理员身份为 demo_admin，不需要输入密码。后端 API 未连接时，课程、Tutor、情景练习、学习记录和管理员只读列表会使用前端 Mock 数据。

### 注册真实用户

打开 http://localhost:5173/register，填写用户名、邮箱和密码。普通注册用户默认角色为 LEARNER，可以使用学习功能，但不能访问管理员接口。

### 创建真实管理员

先在注册页面注册账号，例如用户名为 admin。然后在项目目录执行：

```powershell
docker exec frenchmentor-postgres psql -U frenchmentor -d frenchmentor -c "UPDATE users SET role = 'ADMIN' WHERE username = 'admin';"
```

也可以根据邮箱设置管理员权限：

```powershell
docker exec frenchmentor-postgres psql -U frenchmentor -d frenchmentor -c "UPDATE users SET role = 'ADMIN' WHERE email = 'admin@example.com';"
```

修改权限后退出当前账号，再用原账号密码重新登录。重新登录是必要的，因为 JWT 中保存了登录时的角色信息。

管理员入口：

```text
http://localhost:5173/admin
```

## 本地开发

### 后端

```powershell
cd backend
./mvnw.cmd spring-boot:run
```

### 前端

```powershell
cd frontend
npm ci
npm run dev
```

前端默认地址为 http://localhost:5173，API 地址由 VITE_API_BASE_URL 配置，默认值为 /api/v1。

## 配置

项目提供 .env.example 作为本地开发配置，默认使用 Mock AI Provider，不需要 Qwen API Key 即可运行基础功能。

```dotenv
CHAT_PROVIDER=mock
EMBEDDING_PROVIDER=mock
QWEN_API_KEY=
VITE_ENABLE_DEMO_FALLBACK=true
```

接入真实 Qwen 服务时，在本地配置 QWEN_API_KEY，不要将真实密钥提交到 GitHub。生产配置 .env.production.example 默认关闭 Demo fallback。

## 数据库与演示数据

数据库迁移位于：

```text
backend/src/main/resources/db/migration
```

Flyway 会自动执行迁移。V9__demo_content_seed.sql 为本地演示补充课程、章节、知识点、文档和文档分块数据。

主要数据表：

- users：用户、角色和学习等级
- courses、chapters、knowledge_points：课程内容
- documents、document_chunks：知识库文档和检索分块
- learning_records、mistakes：学习记录和错题
- tutor_conversations、practice_sessions：Tutor 对话和情景练习

## 项目结构

```text
RAG项目/
├── backend/                  # Spring Boot 后端
│   ├── src/main/java/        # 业务模块、API、鉴权和 RAG 服务
│   └── src/main/resources/   # 配置和 Flyway 迁移
├── frontend/                 # React + Vite 前端
│   └── src/                  # 页面、组件、API 和 Mock 数据
├── infra/                    # Docker Compose 和部署配置
├── scripts/                  # 测试、API 冒烟、RAG 评估和部署脚本
├── docs/                     # 产品、设计、测试和部署文档
└── storage/documents/        # 本地文档存储目录
```

## 测试与验证

统一执行：

```powershell
.\\scripts\\test-all.ps1
```

其他验证命令：

```powershell
.\\scripts\\api-smoke-test.ps1
.\\scripts\\run-rag-eval.ps1
.\\scripts\\deploy-smoke-test.ps1
```

生产配置检查：

```powershell
docker compose -f infra/docker-compose.yml -f infra/docker-compose.prod.yml --env-file .env.production.example config
```

## 主要 API

后端 API 前缀为 /api/v1：

- POST /auth/register：注册
- POST /auth/login：登录并获取 JWT
- GET /auth/me：获取当前用户
- GET /courses：课程列表
- GET /chapters/{id}：章节详情
- POST /tutor/conversations：创建 Tutor 对话
- POST /practice/sessions：创建情景练习
- /admin/**：管理员课程和文档管理

管理员接口要求 JWT 中包含 ADMIN 角色，普通学习者访问会返回 403 Forbidden。

## 相关文档

- [开发阶段计划](docs/17-开发阶段计划.md)
- [Demo 演示说明](docs/DEMO.md)
- [部署设计](docs/14-Docker与部署设计.md)
- [测试方案](docs/15-测试方案.md)
- [最终验收报告](docs/最终验收报告.md)
- [设计一致性检查](docs/99-设计一致性检查.md)

## 安全说明

- .env.example 仅用于本地开发，不要直接用于生产环境。
- 不要提交真实的 API Key、JWT Secret、数据库密码或用户密码。
- 生产环境必须替换 JWT Secret、数据库密码、Redis 密码和默认凭据。
- 管理员账号应通过受控的数据库权限流程创建。

## License

本项目用于学习、研究和课程项目展示。
