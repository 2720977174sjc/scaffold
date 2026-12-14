# Backend

Spring Boot 3 / Java 17 服务端模块。数据库、Redis、pgvector 与模型 API 配置从环境变量读取，默认连接本机开发服务；请勿将本机密钥写入配置文件。

主要环境变量：

- `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`
- `REDIS_HOST`、`REDIS_PASSWORD`
- `PGVECTOR_HOST`、`PGVECTOR_USERNAME`、`PGVECTOR_PASSWORD`
- `DASHSCOPE_API_KEY`

在仓库根目录 README 中查看启动说明。Windows 使用 `mvnw.cmd`，macOS/Linux 使用 `./mvnw`。
