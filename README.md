# final exam homework —— 后端 API

课程大作业「final exam homework」**图书馆借阅平台**的后端服务（Spring Boot 3.5.16 + MyBatis-Plus + MySQL 8.0）。已实现完整业务：账号注册/登录（JWT + BCrypt）、RBAC 角色鉴权（`READER` / `LIBRARIAN`）、图书与分类管理、借阅/续借/归还（含逾期惰性判定与罚金）、管理端统计、**电子书在线阅读（R2 存储）**、**管理员封面上传**，共 **32 个业务接口 + 1 个健康检查接口**。

- 前端仓库：`web/`（Vue 3 + TypeScript + Vite，独立 Git 仓库，域名 `https://20261020.xyz`）
- 后端仓库：`API/`（本仓库，独立 Git 仓库，域名 `https://libraryapi.20261020.xyz`）
- 共享契约：根目录 `docs/BUSINESS-CONTRACT.md`（业务阶段唯一依据）、`docs/PLAN-AND-CONTRACT.md`（骨架阶段约定）

## 技术栈与版本

| 组件 | 版本 / 说明 |
|------|-------------|
| Java | 21 |
| Spring Boot | 3.5.16（`spring-boot-starter-parent`） |
| Web / 校验 / 监控 | `spring-boot-starter-web`、`spring-boot-starter-validation`、`spring-boot-starter-actuator` |
| 持久层 | MyBatis-Plus `3.5.19`（`mybatis-plus-spring-boot3-starter` + `mybatis-plus-jsqlparser` 分页必需），**不使用 JPA / Lombok** |
| 数据库驱动 | `com.mysql:mysql-connector-j`（runtime） |
| 鉴权 | `io.jsonwebtoken:jjwt-api/impl/jackson:0.12.6`（HS256，24h 过期）+ `spring-security-crypto`（仅 BCryptPasswordEncoder），**不引入 `spring-boot-starter-security`** |
| 对象存储 | AWS SDK v2 BOM `2.61.4` + `software.amazon.awssdk:s3`，已接入 **Cloudflare R2**：电子书章节 JSON / 原始 EPUB / 管理员上传的封面均存 R2 |
| 人机校验 | Cloudflare Turnstile（`RestClient` 调用 `siteverify`）；**登录接口已接入**：配置 `TURNSTILE_SECRET_KEY` 后强制校验 `turnstileToken`，失败返回 1021；未配置时跳过 |
| 构建 | Maven（保留 `mvnw` / `mvnw.cmd` 与 `.mvn/`） |
| 运行镜像 | `eclipse-temurin:21-jre`（`-Xms64m -Xmx256m -XX:+UseSerialGC`，适配 1.7GB 低内存服务器） |

## 目录结构

```text
API/
├── .github/workflows/
│   ├── deploy.yml                 # push main：Maven 打包 → scp 到服务器 → docker compose 重建 api → health 校验
│   └── keep-alive.yml             # 每 10 分钟 curl 探活（KEEP_ALIVE_URL）
├── .env.example                   # 环境变量样例（不含真实密钥）
├── Dockerfile                     # eclipse-temurin:21-jre 运行 app.jar（限制 JVM 堆内存）
├── docker-compose.yml             # api + mysql:8.0（healthcheck、命名卷 mysql-data、低内存参数）
├── pom.xml
├── sql/
│   ├── schema.sql                 # 建表脚本（sys_user / book_category / book / borrow_record）
│   ├── data.sql                   # 初始数据（5 账号、10 分类、60 图书、24 借阅记录，幂等）
│   └── README.md                  # 导入命令、测试账号、导入后校验
└── src/
    ├── main/
    │   ├── java/com/example/api/
    │   │   ├── ApiApplication.java          # @SpringBootApplication + @MapperScan
    │   │   ├── common/                      # ApiResponse、ErrorCode、BusinessException、GlobalExceptionHandler、RoleConstants
    │   │   ├── config/                      # CorsConfig、MybatisPlusConfig、WebMvcConfig（拦截器注册）、PasswordConfig、R2Config、TurnstileProperties、R2Properties
    │   │   ├── controller/                  # HealthController、AuthController、BookController、CategoryController、BorrowController、UserController
    │   │   │   └── admin/                   # AdminBookController、AdminCategoryController、AdminBorrowController、AdminUserController、AdminStatsController（类上 @RequireRole("LIBRARIAN")）
    │   │   ├── dto/                         # 请求体 DTO（jakarta validation）
    │   │   ├── entity/                      # SysUser、BookCategory、Book、BorrowRecord
    │   │   ├── mapper/                      # 4 个 BaseMapper + 注解 SQL（联表分页、条件扣减/归还库存、统计）
    │   │   ├── security/                    # JwtUtil、AuthInterceptor、@RequireRole、LoginUser、UserContext
    │   │   ├── service/ + service/impl/     # Auth/Book/Borrow/Category/User/Stats/Ebook + Turnstile/R2 存储
    │   │   └── vo/                          # BookVO、BorrowRecordVO、CategoryVO、UserVO、统计 VO 等
    │   └── resources/application.yml        # 全部配置（${ENV:default} 占位）
    └── test/java/com/example/api/ApiApplicationTests.java  # contextLoads + health + 404
```

## 鉴权与业务规则（摘要）

- **统一响应**：`{code,message,data}`；成功 `code=0,message="ok"`；`1xxx` 业务错误返回 **HTTP 200** + `code=1xxx`；400/401/403/404/405/500 的 HTTP 状态与 `code` 同步。分页返回 MyBatis-Plus `IPage`：`{records,total,current,size,pages}`，请求 `page`（从 1 开始）、`size`（默认 10，最大 50）。
- **鉴权**：`AuthInterceptor` 注册于 `/api/**`，放行 `/api/health`、`/api/auth/login`、`/api/auth/register`、`/api/books/**`、`/api/ebooks/**`、`/api/categories` 与 `OPTIONS` 预检。其余接口要求 `Authorization: Bearer <token>`：解析 JWT → 查库校验用户（不存在 401，`status=0` 返回 403「账号已被禁用」）→ 写入 `UserContext` → 校验 `@RequireRole`（方法优先于类，权限不足 403「无权限访问」）。未匹配的 `/api/**` 返回 404。
- **角色**：`READER`（自助注册默认）/ `LIBRARIAN`（管理员）。`/api/admin/**` 全部要求 `LIBRARIAN`。
- **借阅规则**：每人同时在借（`BORROWED`）最多 5 本；借期 30 天；可续借 1 次（+14 天）；存在逾期未还图书时不允许再借；罚金 0.5 元/天，按天向上取整；同一本书未归还前不可重复借阅；扣减/归还库存使用 `UPDATE ... WHERE available_stock > 0` 条件更新并在事务内完成。
- **逾期判定**：库中 `borrow_record.status` 仅存 `BORROWED` / `RETURNED`；读取时惰性派生 `OVERDUE`（`status='BORROWED'` 且 `due_date < NOW()`）与 `overdueDays`，不引入定时任务。归还时结算逾期天数与 `fine`。
- **错误码**：`1001` 库存不足、`1002` 超出借阅上限、`1003` 存在逾期未还、`1004` 不可续借、`1005` 重复借阅、`1006` 图书不存在或已下架、`1007` 借阅记录不存在、`1008` 无权操作他人记录、`1009` 图书存在借阅记录无法删除、`1010` 分类下存在图书、`1011` 用户名已存在、`1012` 原密码错误、`1013` 账号已被禁用、`1014` 总库存不能小于在借数、`1015` ISBN 已存在、`1016` 借阅状态不允许该操作、`1017` 分类不存在、`1018` 分类名已存在、`1019` 读者不存在、`1020` 用户名或密码错误、`1021` 人机验证未通过、`1022` 电子书不存在或已下架、`1023` 电子书内容暂不可用（完整文案见 `ErrorCode` 与契约 §3）。

## 接口一览（32 个业务接口 + 健康检查）

| 分组 | 接口 |
|------|------|
| 认证/个人（登录，除注册/登录外） | `POST /api/auth/register`、`POST /api/auth/login`、`GET /api/auth/me`、`PUT /api/auth/password`、`PUT /api/user/profile` |
| 公开 | `GET /api/categories`、`GET /api/books`、`GET /api/books/{id}`、`GET /api/health` |
| 电子书（公开） | `GET /api/ebooks`（支持 `keyword` / `language`）、`GET /api/ebooks/{bookId}`（含章节目录）、`GET /api/ebooks/{bookId}/chapters/{index}`（章节正文） |
| 借阅（登录） | `POST /api/borrows`、`GET /api/borrows/my`、`PUT /api/borrows/{id}/renew`、`PUT /api/borrows/{id}/return` |
| 管理端 · 图书（LIBRARIAN） | `GET /api/admin/books`、`POST /api/admin/books`、`PUT /api/admin/books/{id}`、`DELETE /api/admin/books/{id}`、`PUT /api/admin/books/{id}/status` |
| 管理端 · 分类 | `POST /api/admin/categories`、`PUT /api/admin/categories/{id}`、`DELETE /api/admin/categories/{id}` |
| 管理端 · 借阅 | `GET /api/admin/borrows`、`PUT /api/admin/borrows/{id}/return` |
| 管理端 · 读者 | `GET /api/admin/users`、`PUT /api/admin/users/{id}/status`、`PUT /api/admin/users/{id}/reset-password` |
| 管理端 · 统计 | `GET /api/admin/stats/overview`、`GET /api/admin/stats/category`、`GET /api/admin/stats/hot` |
| 管理端 · 上传 | `POST /api/admin/uploads/cover`（`multipart/form-data` 字段 `file`，≤2MB，返回 `{url}`） |

> 请求/响应字段与业务错误码以 `docs/BUSINESS-CONTRACT.md` §4 为准。

## 数据库与初始数据

- 库名 `final_exam`（MySQL 8.0，utf8mb4 / utf8mb4_unicode_ci），5 张表：`sys_user`、`book_category`、`book`、`ebook`、`borrow_record`（`book_category 1:N book`，`book 1:1 ebook`，`sys_user 1:N borrow_record`，`book 1:N borrow_record`）。
- 初始数据：5 个账号（`admin / Admin@123`，`reader01`~`reader03 / Reader@123` 正常，`reader04 / Reader@123` 禁用）、10 个分类、80 本图书（77 上架 / 3 下架；其中 id 61–80 为 20 本带电子书的公版名著，2/8/19 号库存为 0）、20 条电子书资源、24 条借阅记录（9 在借 / 15 已归还，含逾期未还、逾期归还、续借样本）。
- 导入方式见 `sql/README.md`；应用启动**不会**自动执行脚本。

## 环境变量表

`.env.example` 中的每个键：

| 变量 | 默认值 | 说明 |
|------|--------|------|
| `MYSQL_ROOT_PASSWORD` | 空 | MySQL root 密码（仅 docker-compose 的 `db` 服务使用，必填） |
| `MYSQL_DATABASE` | `final_exam` | MySQL 自动创建的数据库名 |
| `MYSQL_USER` | `finalexam` | 应用使用的 MySQL 账号 |
| `MYSQL_PASSWORD` | 空 | 应用账号密码（必填） |
| `DB_URL` | `jdbc:mysql://db:3306/final_exam?...` | 应用 JDBC 连接串；Docker 内主机名为 `db`；本地运行不设置时默认连 `localhost:3306` |
| `TURNSTILE_SECRET_KEY` | 空 | Cloudflare Turnstile 服务端密钥；为空表示未启用（登录跳过人机校验）；填写后登录必须携带有效 `turnstileToken`，否则返回 1021 |
| `R2_ENDPOINT` | 空 | R2 S3 兼容接口地址（`https://<account-id>.r2.cloudflarestorage.com`） |
| `R2_ACCESS_KEY_ID` | 空 | R2 Access Key ID |
| `R2_SECRET_ACCESS_KEY` | 空 | R2 Secret Access Key |
| `R2_BUCKET` | 空 | R2 存储桶名称 |
| `R2_PUBLIC_BASE_URL` | 空 | R2 公开访问基础 URL（`r2.dev` 或自定义域名） |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,https://20261020.xyz,https://libraryapi.20261020.xyz` | 允许跨域的前端来源，逗号分隔 |

其他可选环境变量（有默认值，未列入 `.env.example`）：

| 变量 | 默认值 | 说明 |
|------|--------|------|
| `SERVER_PORT` | `8080` | 服务端口 |
| `DB_USERNAME` / `DB_PASSWORD` | `${MYSQL_USER:finalexam}` / `${MYSQL_PASSWORD:}` | 数据库账号密码；未设置时自动回退读取 `MYSQL_USER` / `MYSQL_PASSWORD` |
| `JWT_SECRET` | `application.yml` 内置开发默认值（≥32 字节） | HS256 签名密钥；**生产环境建议在服务器 `.env` 覆盖为非空强随机值**（不要设为空串，否则密钥长度不足会启动失败） |
| `JWT_EXPIRE_MS` | `86400000` | JWT 有效期（毫秒），默认 24 小时 |
| `UPLOAD_MAX_FILE_SIZE` / `UPLOAD_MAX_REQUEST_SIZE` | `10MB` / `20MB` | multipart 单文件 / 单请求上限 |
| `TURNSTILE_VERIFY_URL` / `TURNSTILE_ENABLED` | 官方地址 / `true` | Turnstile 校验地址与总开关 |
| `LOG_LEVEL` | `INFO` | `com.example.api` 包日志级别 |

## 本地启动

要求 JDK 21、Maven 3.9+，以及可访问的 MySQL（或仅启动上下文验证）：

```bash
# 仅编译打包与测试（无需 MySQL：Hikari initialization-fail-timeout=-1）
mvn -B package

# 本地运行（默认连 jdbc:mysql://localhost:3306/final_exam，账号 finalexam）
export DB_USERNAME=finalexam DB_PASSWORD=你的密码
mvn spring-boot:run
# 验证
curl http://localhost:8080/api/health
```

## Docker 启动（api + MySQL）

```bash
cp .env.example .env    # 填写 MYSQL_ROOT_PASSWORD / MYSQL_PASSWORD 等真实值
docker compose up -d --build
# 首次启动后导入表结构与初始数据（见 sql/README.md）
docker compose exec -T db sh -c 'mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE"' < sql/schema.sql
docker compose exec -T db sh -c 'mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE"' < sql/data.sql
```

说明：

- `api` 与 `db` 端口均只绑定 `127.0.0.1`，不直接对公网暴露，由宿主机 Caddy 反代（经 Cloudflare Tunnel 回源）。
- `db` 使用 `mysql:8.0`，附加低内存参数 `--innodb-buffer-pool-size=64M --performance-schema=OFF --max-connections=60`，数据持久化到命名卷 `mysql-data`。
- `db` 健康检查通过后（`mysqladmin ping`）才启动 `api`（`depends_on.condition: service_healthy`）。
- 应用启动**不会**自动执行 SQL 脚本。

## 服务器部署约定（当前环境）

- 前端静态目录：`/var/www/final-exam-homework/web`（`caddy:caddy`），由前端仓库部署流程写入。
- 后端部署目录：`/opt/final-exam-homework/api`，存放 `app.jar`、`Dockerfile`、`docker-compose.yml` 与 `.env`；`.env` 仅存于服务器（chmod 600），CI 只上传前三者。
- **流量入口**：阿里云对未备案域名 80/443 直接回源会返回 `403 Non-compliance ICP Filing`，因此 `20261020.xyz` 与 `libraryapi.20261020.xyz` 在 Cloudflare 上配置为 **Proxied CNAME → 既有 Cloudflare Tunnel**（`e482e44a-1001-4da3-95f2-1232bb861557.cfargotunnel.com`），Tunnel ingress 指向 `https://127.0.0.1:443`（`noTLSVerify`）；宿主机 Caddy 负责 Let's Encrypt 证书与反代（`20261020.xyz` → 静态目录 + SPA fallback，`libraryapi.20261020.xyz` → `127.0.0.1:8080`）。
- GitHub Secrets：`DEPLOY_HOST`（`8.148.208.106`）、`DEPLOY_PORT`（`22`）、`DEPLOY_USER`（`root`）、`DEPLOY_SSH_KEY_B64`（部署私钥 Base64）、`KEEP_ALIVE_URL`（`https://libraryapi.20261020.xyz/api/health`）。
- 部署 workflow 已加 `timeout-minutes` 与 SSH `ConnectTimeout`/保活参数，服务器不可达时快速失败而非长时间挂起。

## 电子书与 R2

- 存储：R2 桶内 `ebooks/content/{code}.json`（清洗后的章节 JSON，在线阅读数据源）、`ebooks/epub/{code}.epub`（原始 EPUB）、`covers/{uuid}.{ext}`（管理员上传封面）。MySQL `ebook` 表仅存元数据与对象 key。
- 生成：`python scripts/build_ebooks.py --source <EPUB目录> --meta scripts/ebooks-meta.json --out <产物目录>`，再用 `scripts/java/R2Uploader.java` 上传到 R2。
- 设计说明见根目录 `docs/EBOOK-FEATURE-CONTRACT.md`。

## 当前阶段待办

- Turnstile 生产密钥（当前服务器/前端使用 Cloudflare 官方测试 key，需要正式环境时替换 `VITE_CLOUDFLARE_TURNSTILE_SITE_KEY` 与服务器 `TURNSTILE_SECRET_KEY`）；管理员 EPUB 文件在线解析上传（当前 20 本电子书由 `scripts/build_ebooks.py` 离线生成并上传 R2）。
- 截图与对话记录维护（根目录 `AI-CONVERSATION.md` / `.txt`、`ai-screenshots/`）。
- 将两个仓库的 Git 提交身份由占位改为真实「学号-姓名」。
