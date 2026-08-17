# FrenchMentor AI

FrenchMentor AI 是一个面向法语学习者的 AI 学习平台，提供课程学习、知识库检索、AI Tutor 对话、情景练习、学习记录和管理员内容管理能力。

项目当前已完成 Phase 0-14，包含前后端实现、数据库迁移、RAG 检索、AI 交互、测试脚本、Docker Compose 部署模拟和演示数据。

## 功能概览

- 用户注册、登录、退出和 JWT 会话恢复
- 法语课程、章节和知识点浏览
- 文档上传、解析、分块和向量化
- 基于 PostgreSQL + PGVector 的 RAG 检索
- AI Tutor：根据知识库内容回答法语学习问题
- Agent Practice：旅行、点餐、租房等情景对话练习
- 学习记录、练习总结和错题展示
- 管理员课程、章节、知识点和文档管理
- API 未连接时的前端演示 Mock 数据
- Docker Compose 一键启动 PostgreSQL、Redis、后端和前端

## 技术栈

| 模块 | 技术 |
| --- | --- |
| 后端 | Java 21、Spring Boot 3、Maven、Spring Security、JWT |
| 数据库 | PostgreSQL 16、PGVector、Flyway |
| 缓存 | Redis 7 |
| AI/RAG | LangChain4j、Qwen、向量检索、可配置 Mock Provider |
| 前端 | React、TypeScript、Vite、React Router、TanStack Query、Zustand |
| 部署 | Docker、Docker Compose、Nginx |

## 快速开始

### 环境要求

- Docker Desktop
- Docker Compose
- Node.js 20+（仅进行前端本地开发时需要）
- Java 21 和 Maven（仅进行后端本地开发时需要）

### 1. 获取项目

\`\`\`powershell
git clone <你的 GitHub 仓库地址>
cd RAG项目
\`\`\`

### 2. 启动完整系统

项目提供了本地示例配置，不包含真实 API Key：

\`\`\`powershell
docker compose -f infra/docker-compose.yml --env-file .env.example up -d --build
\`\`\`

启动完成后访问：

- 前端：http://localhost:5173
- 后端健康检查：http://localhost:8080/api/v1/health
- 管理后台：http://localhost:5173/admin

查看服务状态：

\`\`\`powershell
docker compose -f infra/docker-compose.yml ps
\`\`\`

停止服务：

\`\`\`powershell
docker compose -f infra/docker-compose.yml --env-file .env.example down
\`\`\`

## 登录方式

### 演示模式

打开 http://localhost:5173/login，点击 \`Enter demo workspace\`，即可进入演示管理员工作区。

演示管理员身份为 \`demo_admin\`，演示模式不需要输入密码。当前端无法连接后端 API 时，课程、AI Tutor、情景练习、学习记录和管理员只读列表会使用本地 Mock 数据。

### 真实用户注册

打开 http://localhost:5173/register，填写用户名、邮箱和密码。普通注册用户默认角色为 \`LEARNER\`，可以使用课程学习、Tutor 和练习功能，但不能访问管理员接口。

### 创建真实管理员

先在注册页创建账号，例如用户名为 \`admin\`，然后在项目目录的 PowerShell 中执行：

\`\`\`powershell
docker exec frenchmentor-postgres psql -U frenchmentor -d frenchmentor -c "UPDATE users SET role = 'ADMIN' WHERE username = 'admin';"
\`\`\`

也可以根据邮箱提升权限：

\`\`\`powershell
docker exec frenchmentor-postgres psql -U frenchmentor -d frenchmentor -c "UPDATE users SET role = 'ADMIN' WHERE email = 'admin@example.com';"
\`\`\`

执行后退出当前会话，再使用原账号密码重新登录。重新登录是必要的，因为 JWT 中保存了登录时的角色信息。管理员入口为 http://localhost:5173/admin。

## 本地开发

### 后端

\`\`\`powershell
cd backend
./mvnw spring-boot:run
\`\`\`

Windows PowerShell 也可以使用：

\`\`\`powershell
cd backend
./mvnw.cmd spring-boot:run
\`\`\`

### 前端

\`\`\`powershell
cd frontend
npm ci
npm run dev
\`\`\`

前端默认访问 http://localhost:5173，API 基地址由 \`VITE_API_BASE_URL\` 配置，默认值为 \`/api/v1\`。

## 配置说明

复制 \`.env.example\` 为本地配置文件后按需修改。示例配置默认使用 Mock AI Provider，因此不需要 Qwen API Key 即可运行基础功能。

重要配置包括：

\`\`\`dotenv
CHAT_PROVIDER=mock
EMBEDDING_PROVIDER=mock
QWEN_API_KEY=
VITE_ENABLE_DEMO_FALLBACK=true
\`\`\`

接入真实 Qwen 服务时，请在本地环境配置 \`QWEN_API_KEY\`，不要把真实密钥提交到 GitHub。生产示例配置 \`.env.production.example\` 默认关闭前端 Demo fallback。

## 数据库与演示数据

数据库迁移位于 \`backend/src/main/resources/db/migration\`，由 Flyway 自动执行。迁移 \`V9__demo_content_seed.sql\` 会为本地演示补充课程、章节、知识点、文档和文档分块数据。

主要数据表包括：

- \`users\`：用户、角色和学习等级
- \`courses\`、\`chapters\`、\`knowledge_points\`：课程内容
- \`documents\`、\`document_chunks\`：知识库文档和检索分块
- \`learning_records\`、\`mistakes\`：学习记录和错题
- \`tutor_conversations\`、\`practice_sessions\`：AI 对话和情景练习

## 项目结构

\`\`\`text
RAG项目/
├── backend/                  # Spring Boot 后端
│   ├── src/main/java/        # 业务模块、API、鉴权和 RAG 服务
│   └── src/main/resources/   # 配置和 Flyway 数据库迁移
├── frontend/                 # React + Vite 前端
│   └── src/                  # 页面、组件、API 和本地演示数据
├── infra/                    # Docker Compose、生产模拟配置和 PostgreSQL 初始化
├── scripts/                  # 测试、API 冒烟、RAG 评估和部署检查脚本
├── docs/                     # 产品、设计、测试、部署和阶段文档
└── storage/documents/        # 本地文档存储目录
\`\`\`

## 测试与验证

推荐使用统一测试脚本：

\`\`\`powershell
.\\scripts\\test-all.ps1
\`\`\`

该脚本会执行后端测试、前端 lint、前端构建、Docker Compose 启动、健康检查和 API 冒烟测试。

其他常用命令：

\`\`\`powershell
.\\scripts\\api-smoke-test.ps1
.\\scripts\\run-rag-eval.ps1
.\\scripts\\deploy-smoke-test.ps1
\`\`\`

生产配置检查：

\`\`\`powershell
docker compose -f infra/docker-compose.yml -f infra/docker-compose.prod.yml --env-file .env.production.example config
\`\`\`

## API 入口

后端 API 前缀为 \`/api/v1\`，主要接口包括：

- \`POST /auth/register\`：注册用户
- \`POST /auth/login\`：登录并获取 JWT
- \`GET /auth/me\`：获取当前用户
- \`GET /courses\`：课程列表
- \`GET /chapters/{id}\`：章节详情
- \`POST /tutor/conversations\`：创建 Tutor 对话
- \`POST /practice/sessions\`：创建情景练习
- \`/admin/**\`：管理员课程和文档管理接口

管理员接口要求 JWT 中包含 \`ADMIN\` 角色，普通学习者访问会返回 \`403 Forbidden\`。

## 文档

- [开发阶段计划](docs/17-开发阶段计划.md)
- [Demo 演示说明](docs/DEMO.md)
- [部署设计](docs/14-Docker与部署设计.md)
- [测试方案](docs/15-测试方案.md)
- [最终验收报告](docs/最终验收报告.md)
- [设计一致性检查](docs/99-设计一致性检查.md)

## 安全说明

- \`.env.example\` 仅包含本地开发默认值，不要直接用于生产环境。
- 不要提交真实的 Qwen API Key、JWT Secret、数据库密码或用户密码。
- 生产环境应替换 \`JWT_SECRET\`、数据库密码、Redis 密码和所有默认凭据。
- 管理员账号应通过受控的数据库初始化或后台权限流程创建。

## License

本项目用于学习、研究和课程项目展示。正式开源前请根据实际需要补充 License 文件。
