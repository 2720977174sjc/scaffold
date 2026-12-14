# scaffold

自用的前后端项目框架，包含 Spring Boot 后端与 Vue 3 前端。

## 目录结构

- `backend/` — Spring Boot 3 / Java 17 后端
- `frontend/` — Vue 3 / Vite 前端

## 开发环境

- Java 17+
- Node.js 20.19+ 或 22.12+
- PostgreSQL、Redis（按需启动）

## 启动后端

先按本机环境配置 `backend/src/main/resources/application.yml` 中的数据库、Redis、向量数据库和模型 API 参数，再运行：

```bash
cd backend
./mvnw spring-boot:run
```

Windows 可运行 `mvnw.cmd spring-boot:run`。

## 启动前端

```bash
cd frontend
npm ci
cp .env.example .env.development
npm run dev
```

Windows PowerShell 可用 `Copy-Item .env.example .env.development` 替代 `cp`。
