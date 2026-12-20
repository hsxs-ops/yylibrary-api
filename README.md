# final exam homework —— 后端 API

课程大作业「final exam homework」前后端分离项目的后端服务。**当前阶段仅搭建骨架**：已配置技术栈、统一响应/异常处理、CORS、MyBatis-Plus 分页、R2 与 Turnstile 配置骨架、健康检查接口与部署配置，**不包含任何业务功能与业务接口**。

- 前端仓库：`web/`（Vue 3 + TypeScript + Vite，独立 Git 仓库，域名 `https://20261020.xyz`）
- 后端仓库：`API/`（本仓库，独立 Git 仓库）
- 共享契约：根目录 `docs/PLAN-AND-CONTRACT.md`

> **域名已确定**：后端根域名为 `https://libraryapi.20261020.xyz`。本文档、工作流、`.env.example` 与配置默认值均已统一为真实域名。

## 技术栈与版本

| 组件 | 版本 / 说明 |
|------|-------------|
| Java | 21 |
| Spring Boot | 3.5.16（`spring-boot-starter-parent`） |
| Web / 校验 / 监控 | `spring-boot-starter-web`、`spring-boot-starter-validation`、`spring-boot-starter-actuator` |
| 持久层 | MyBatis-Plus `3.5.19`（`mybatis-plus-spring-boot3-starter` + `mybatis-plus-jsqlparser` 分页必需），**不使用 JPA** |
| 数据库驱动 | `com.mysql:mysql-connector-j`（runtime） |
| 对象存储 | AWS SDK v2 BOM `2.61.4` + `software.amazon.awssdk:s3`（兼容 Cloudflare R2） |
| 构建 | Maven（保留 `mvnw` / `mvnw.cmd` 与 `.mvn/`） |
| 人机校验 | Cloudflare Turnstile（`RestClient` 调用 `siteverify`，骨架占位） |
| 运行镜像 | `eclipse-temurin:21-jre` |

## 目录结构

```text
API/
├── .github/workflows/
│   ├── deploy.yml                 # push main：Maven 打包 → scp 到服务器 → docker compose 重建 api → health 校验
│   └── keep-alive.yml             # 每 10 分钟 curl 探活（KEEP_ALIVE_URL）
├── .env.example                   # 环境变量样例（全部留空/默认，不含真实密钥）
├── .gitignore
├── Dockerfile                     # eclipse-temurin:21-jre 运行 app.jar
├── docker-compose.yml             # api + mysql:8.0（healthcheck、命名卷 mysql-data）
├── pom.xml
├── mvnw / mvnw.cmd / .mvn/
├── sql/
│   ├── schema.sql                 # 建表脚本（占位模板，仅注释）
│   ├── data.sql                   # 初始数据脚本（占位模板，仅注释）
│   └── README.md                  # 执行顺序、字符集、业务表设计 TODO 清单
└── src/
    ├── main/
    │   ├── java/com/example/api/
    │   │   ├── ApiApplication.java            # @SpringBootApplication + @MapperScan("com.example.api.mapper")
    │   │   ├── common/
    │   │   │   ├── ApiResponse.java           # 统一响应体与静态工厂
    │   │   │   ├── ErrorCode.java             # 错误码枚举
    │   │   │   ├── BusinessException.java     # 业务异常（code 默认 400）
    │   │   │   └── GlobalExceptionHandler.java# 全局异常处理（HTTP 状态与 code 同步）
    │   │   ├── config/
    │   │   │   ├── CorsConfig.java            # /api/** CORS 白名单
    │   │   │   ├── MybatisPlusConfig.java     # 分页插件 PaginationInnerInterceptor(DbType.MYSQL)
    │   │   │   ├── TurnstileProperties.java   # turnstile.* 配置绑定
    │   │   │   ├── R2Properties.java          # r2.* 配置绑定
    │   │   │   └── R2Config.java              # 凭证齐全时才创建 S3Client，启动不连网
    │   │   ├── controller/HealthController.java   # GET /api/health
    │   │   ├── service/TurnstileService.java      # 人机校验骨架
    │   │   ├── service/R2StorageService.java      # 对象存储骨架（upload / publicUrl）
    │   │   ├── service/impl/package-info.java     # 占位包 TODO
    │   │   ├── mapper/package-info.java           # 占位包 TODO
    │   │   ├── entity/package-info.java           # 占位包 TODO
    │   │   └── dto/package-info.java              # 占位包 TODO
    │   └── resources/application.yml          # 全部配置（${ENV:default} 占位）
    └── test/java/com/example/api/ApiApplicationTests.java  # contextLoads + health + 404
```

## 环境变量表

`.env.example` 中的每个键：

| 变量 | 默认值 | 说明 |
|------|--------|------|
| `MYSQL_ROOT_PASSWORD` | 空 | MySQL root 密码（仅 docker-compose 的 `db` 服务使用，必填） |
| `MYSQL_DATABASE` | `final_exam` | MySQL 自动创建的数据库名 |
| `MYSQL_USER` | `finalexam` | 应用使用的 MySQL 账号 |
| `MYSQL_PASSWORD` | 空 | 应用账号密码（必填） |
| `DB_URL` | `jdbc:mysql://db:3306/final_exam?...` | 应用 JDBC 连接串；Docker 内主机名为 `db`；本地运行不设置时默认连 `localhost:3306` |
| `TURNSTILE_SECRET_KEY` | 空 | Cloudflare Turnstile 服务端密钥；为空表示未启用 |
| `R2_ENDPOINT` | 空 | R2 S3 兼容接口地址（`https://<account-id>.r2.cloudflarestorage.com`） |
| `R2_ACCESS_KEY_ID` | 空 | R2 Access Key ID |
| `R2_SECRET_ACCESS_KEY` | 空 | R2 Secret Access Key |
| `R2_BUCKET` | 空 | R2 存储桶名称 |
| `R2_PUBLIC_BASE_URL` | 空 | R2 公开访问基础 URL（自定义域名 / r2.dev），用于拼接 `publicUrl` |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,https://20261020.xyz,https://libraryapi.20261020.xyz` | 允许跨域的前端来源，逗号分隔（含本地开发、生产前端域名与生产后端域名） |

其他可选环境变量（有默认值，未列入 `.env.example`）：

| 变量 | 默认值 | 说明 |
|------|--------|------|
| `SERVER_PORT` | `8080` | 服务端口 |
| `DB_USERNAME` / `DB_PASSWORD` | `${MYSQL_USER:finalexam}` / `${MYSQL_PASSWORD:}` | 数据库账号密码；未设置时自动回退读取 `MYSQL_USER` / `MYSQL_PASSWORD`（Docker 部署时直接复用 `.env` 中的同名键，无需重复配置） |
| `UPLOAD_MAX_FILE_SIZE` / `UPLOAD_MAX_REQUEST_SIZE` | `10MB` / `20MB` | multipart 单文件 / 单请求上限 |
| `TURNSTILE_VERIFY_URL` | `https://challenges.cloudflare.com/turnstile/v0/siteverify` | Turnstile 校验地址 |
| `TURNSTILE_ENABLED` | `true` | Turnstile 总开关 |
| `LOG_LEVEL` | `INFO` | `com.example.api` 包日志级别（开发期可设 `DEBUG`） |

> **说明**：`application.yml` 中数据库账号密码写作 `${DB_USERNAME:${MYSQL_USER:finalexam}}` 与 `${DB_PASSWORD:${MYSQL_PASSWORD:}}`：优先使用 `DB_USERNAME` / `DB_PASSWORD`，未设置时回退到 Docker `.env` 中已有的 `MYSQL_USER` / `MYSQL_PASSWORD`，因此 `.env.example` 无需新增键即可让 `api` 容器连上 `db`。

## 骨架实现说明

- **健康检查** `GET /api/health`：公开、无需 token，直接返回 `ApiResponse.ok(Map.of("status", "UP"))`，不访问数据库 / R2 / Turnstile。
- **数据库未启动也能启动**：`spring.datasource.hikari.initialization-fail-timeout: -1`，Hikari 启动时不强校验连接，MySQL 未运行时应用仍可启动、`/api/health` 可访问（涉及数据库的接口会报错，属预期）。
- **R2 未配置也能启动**：`R2Config` 仅当 `r2.endpoint`、`r2.access-key-id`、`r2.secret-access-key` 均非空白时才创建 `S3Client` Bean（自定义 `Condition` 判断，因 yml 中占位属性始终存在）。`R2StorageService` 通过 `ObjectProvider<S3Client>` 延迟获取；未配置时 `isConfigured()` 为 false，调用 `upload()` 抛 `BusinessException(500, "对象存储未配置")`；启动阶段不访问网络。`publicUrl(key)` 在未配置 `r2.public-base-url` 时返回规范化后的 key（去首斜杠），`upload()` 返回 `publicUrl(key)`。
- **Turnstile 生效规则**：`turnstile.enabled` 默认 `true`，但仅当 `turnstile.secret-key` 非空白时 `TurnstileService#isConfigured()` 才为 true；未配置或显式 `TURNSTILE_ENABLED=false` 时 `verify()` 直接返回 `false` 且不发网络请求；网络/解析异常返回 `false` 并记 warn 日志。本阶段不强制任何业务接口校验。
- **全局异常**：`BusinessException` 按 code 映射 HTTP 状态；参数校验类异常 → 400；`NoResourceFoundException` / `NoHandlerFoundException` → 404；`HttpRequestMethodNotSupportedException` → HTTP 405 且 body `code=405`（契约错误码表未列 405，按“HTTP 与 code 同步”原则补充）；兜底 `Exception` → 500 且不泄漏堆栈。
- **分页插件**：`MybatisPlusConfig` 注册 `MybatisPlusInterceptor` + `PaginationInnerInterceptor(DbType.MYSQL)`，单页上限 `maxLimit=100`。
- **CORS**：仅 `/api/**`，方法 `GET/POST/PUT/PATCH/DELETE/OPTIONS`，`allowCredentials=true`，`allowedHeaders=*`，`maxAge=3600`；允许来源从 `app.cors.allowed-origins` 读取（逗号分隔）。
- **Jackson**：`time-zone: Asia/Shanghai`，`default-property-inclusion: always`（`data` 为 null 时仍输出 `"data": null`，保证前端统一解包）。

## 本地启动

前置：JDK 21、Maven 3.9+（本机为便携安装，需先设置环境变量）：

```bash
export JAVA_HOME="C:\Users\xiaohanyi\tools\jdk-21.0.13.1+2"
export PATH="/c/Users/xiaohanyi/tools/apache-maven-3.9.16/bin:$JAVA_HOME/bin:$PATH"
cd "/d/yylibrary/final exam homework/API"
```

方式一：直接运行

```bash
mvn spring-boot:run
```

方式二：打包后运行

```bash
mvn -B package
"$JAVA_HOME/bin/java" -jar target/api-0.0.1-SNAPSHOT.jar
```

> 提示：在 Git Bash 下若 `java -version` 不是 21（系统另有旧版 JDK），请像上面这样用 `"$JAVA_HOME/bin/java"` 显式指定 JDK 21；Maven 会直接读取 `JAVA_HOME`，不受影响。

验证（无需 MySQL、无需 R2 / Turnstile 凭证）：

```bash
curl http://localhost:8080/api/health
# 期望输出：{"code":0,"message":"ok","data":{"status":"UP"}}

curl -i http://localhost:8080/api/not-exist
# 期望：HTTP/1.1 404 + {"code":404,"message":"资源不存在","data":null}
```

> 未启动 MySQL 时启动日志中可能出现 Hikari 连接失败告警，属预期，不影响启动与 `/api/health`。

## Docker 启动

```bash
cd "/d/yylibrary/final exam homework/API"
cp .env.example .env
# 编辑 .env：填写 MYSQL_ROOT_PASSWORD、MYSQL_PASSWORD，并按需填写 TURNSTILE_*、R2_*
# 本地构建镜像需要 app.jar：先 mvn -B clean package -DskipTests && cp target/api-0.0.1-SNAPSHOT.jar app.jar
docker compose up -d --build
docker compose ps
curl http://localhost:8080/api/health
```

说明：

- `api` 与 `db` 端口均只绑定 `127.0.0.1`，不直接对公网暴露，由宿主机 Caddy 反代。
- `db` 使用 `mysql:8.0`，`utf8mb4` / `utf8mb4_unicode_ci`，数据持久化到命名卷 `mysql-data`。
- `db` 健康检查通过后（`mysqladmin ping`）才启动 `api`（`depends_on.condition: service_healthy`）。healthcheck 使用 `CMD-SHELL` 以便在容器内展开 `$$MYSQL_ROOT_PASSWORD`。
- 首次启动后按 `sql/README.md` 导入 `sql/schema.sql` 与 `sql/data.sql`（应用不会自动执行）。

## 服务器首次初始化约定

1. 安装 **Caddy**、**Docker**、**Docker Compose**（Compose v2 插件，使用 `docker compose` 命令）。
2. 创建部署 SSH 用户，并将其加入 `docker` 组（`usermod -aG docker <user>`），确保可免密执行 `docker compose`。
3. 前端静态目录：`/var/www/final-exam-homework/web`，属主 `caddy:caddy`（由前端仓库部署流程写入）。
4. 后端部署目录：`/opt/final-exam-homework/api`，存放 `app.jar`、`Dockerfile`、`docker-compose.yml` 与 `.env`。
5. `.env` 仅保存在服务器该目录，**不进仓库、不由 CI 覆盖**（CI 只上传 `app.jar`、`Dockerfile`、`docker-compose.yml`）。
6. DNS（Cloudflare 托管）：`20261020.xyz`（前端）与后端根域名 `libraryapi.20261020.xyz` 均指向服务器 IP `8.148.208.106`；Caddy 负责 HTTPS 证书与反代（前端静态资源 + `/api` → `127.0.0.1:8080`）。
7. **域名已确定**：后端根域名为 `https://libraryapi.20261020.xyz`，`.github/workflows/deploy.yml` 健康校验 URL 与 `keep-alive.yml` 对应的 `KEEP_ALIVE_URL` Secret 均已按此配置。

## GitHub Secrets 清单

在仓库 Settings → Secrets and variables → Actions 中配置：

| Secret | 必填 | 说明 |
|--------|------|------|
| `DEPLOY_HOST` | 是 | 服务器 IP / 主机名 |
| `DEPLOY_PORT` | 否 | SSH 端口，缺省 `22` |
| `DEPLOY_USER` | 是 | 部署 SSH 用户名（需在 `docker` 组） |
| `DEPLOY_SSH_KEY_B64` | 是 | 部署私钥的 Base64 编码（`base64 -w0 deploy_key`） |
| `KEEP_ALIVE_URL` | 是 | 探活地址，设为 `https://libraryapi.20261020.xyz/api/health` |

> `deploy.yml` 中健康校验 URL 为 `https://libraryapi.20261020.xyz/api/health`（域名已确定）。**严禁**把 `.env` 或任何密钥写入仓库。

## 服务器 `.env` 键清单

服务器 `/opt/final-exam-homework/api/.env` 需包含：

- `MYSQL_ROOT_PASSWORD`、`MYSQL_DATABASE`、`MYSQL_USER`、`MYSQL_PASSWORD`
- `DB_URL`（Docker 内为 `jdbc:mysql://db:3306/final_exam?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai`）
- `TURNSTILE_SECRET_KEY`
- `R2_ENDPOINT`、`R2_ACCESS_KEY_ID`、`R2_SECRET_ACCESS_KEY`、`R2_BUCKET`、`R2_PUBLIC_BASE_URL`
- `CORS_ALLOWED_ORIGINS`（可选，默认 `http://localhost:5173,https://20261020.xyz,https://libraryapi.20261020.xyz`）

## 接口契约

### 统一响应

所有接口返回 `ApiResponse<T>`：

```json
{ "code": 0, "message": "ok", "data": {} }
```

- `code === 0` 表示成功，`message` 固定为 `"ok"`。
- 静态工厂：`ApiResponse.ok()`、`ApiResponse.ok(T data)`、`ApiResponse.error(int code, String message)`（`data` 为 `null`）。
- **HTTP 状态码与 `code` 同步**：错误场景同时返回对应 HTTP 状态码与 `ApiResponse.error(code, message)`，不以 200 包装错误。

### 错误码表

| code | 含义 | 对应 HTTP 状态 |
|------|------|----------------|
| 0 | 成功 | 200 |
| 400 | 参数校验失败 | 400 |
| 401 | 未认证或登录失效 | 401 |
| 403 | 无权限 | 403 |
| 404 | 资源不存在 | 404 |
| 405 | 请求方法不支持（框架层补充，契约表未列） | 405 |
| 409 | 冲突（预留，本阶段不使用） | 409 |
| 500 | 系统错误 | 500 |

### 骨架期接口

| 方法 | 路径 | 鉴权 | 说明 |
|------|------|------|------|
| GET | `/api/health` | 公开 | 返回 `{"code":0,"message":"ok","data":{"status":"UP"}}` |

### 鉴权约定（本阶段仅预留）

- 请求头：`Authorization: Bearer <token>`。
- 前端收到 HTTP 401 或 `code === 401` 且请求需鉴权时清空会话并跳转 `/login?redirect=<当前路径>`（`redirect` 仅允许站内相对路径，防开放重定向）。本阶段后端不实现登录接口与鉴权拦截。

### 分页契约（仅约定，不实现）

- 请求参数：`page`（从 1 开始）、`size`。
- 响应 `data`：`{ "records": T[], "total": number, "current": number, "size": number, "pages": number }`，与 MyBatis-Plus `IPage<T>` 序列化字段一致。
- 分页插件已在 `MybatisPlusConfig` 注册（`PaginationInnerInterceptor(DbType.MYSQL)`，`maxLimit=100`）。

## 待定 / TODO 清单

1. ~~后端根域名~~（已确定：`https://libraryapi.20261020.xyz`，DNS 由 Cloudflare 托管，指向服务器 `8.148.208.106`）。
2. GitHub 远程仓库与 Actions Secrets 实际配置。
3. `sql/schema.sql` / `sql/data.sql` 原创业务表与初始数据（≥2 表、≥1 关联、≥1 表 50+ 条，不得照搬课堂案例）。
4. 登录 / 鉴权实现（接口、token 机制、拦截器、与前端 `/login` 联调）。
5. R2 与 Turnstile 真实密钥及业务接入。
