# SQL 脚本说明

本目录存放数据库建表脚本与初始数据脚本。**当前阶段仅搭骨架，`schema.sql` 与 `data.sql` 均为注释占位模板，不含任何真实业务表与数据。**

## 文件

| 文件 | 作用 | 当前状态 |
|------|------|----------|
| `schema.sql` | 建库 / 建表 / 索引 / 外键 | 仅注释占位 |
| `data.sql` | 初始数据 INSERT | 仅注释占位 |

## 执行顺序

1. 先执行 `schema.sql`（建表、索引、外键）；
2. 再执行 `data.sql`（插入初始数据，必须满足外键引用顺序：先主表后子表）。

## 执行方式

### 方式一：本机 mysql 客户端（手工部署 / 本地已安装 MySQL）

```bash
# 1. 建库（如尚未创建；Docker 部署时由 MYSQL_DATABASE 自动创建）
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS final_exam DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 2. 建表（使用业务账号 finalexam，按提示输入密码）
mysql -u finalexam -p final_exam < sql/schema.sql

# 3. 导入初始数据
mysql -u finalexam -p final_exam < sql/data.sql
```

### 方式二：Docker 部署（MySQL 容器已运行）

```bash
# 在服务器 /opt/final-exam-homework/api 目录下执行（容器名 finalexam-db）
docker exec -i finalexam-db sh -c 'mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE"' < sql/schema.sql
docker exec -i finalexam-db sh -c 'mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE"' < sql/data.sql
```

> 注意：应用启动时**不会自动执行** `sql/` 下的脚本（脚本不在 classpath 中），需按上述方式手工导入。

## 字符集要求

- 数据库、数据表、连接统一使用 **utf8mb4**（推荐排序规则 `utf8mb4_unicode_ci`）。
- `docker-compose.yml` 中 MySQL 已配置 `--character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci`。
- 每张表建表语句末尾统一写 `ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci`。
- JDBC 连接串已带 `useUnicode=true&characterEncoding=utf8`。

## 业务表设计 TODO 清单

业务确定后，请按以下要求补全脚本（必须原创，**不得照搬课堂案例**）：

- [ ] 至少 **2 张**业务表；
- [ ] 至少 **1 组**外键 / 关联关系（如主表 `id` ← 子表 `xxx_id`，并为关联列建立索引）；
- [ ] 至少 **1 张**表准备 **50 条以上**初始数据（建议 50~100 条，覆盖列表/分页展示）；
- [ ] 业务主题原创，贴合本项目实际场景；
- [ ] 每张表：主键（`BIGINT UNSIGNED AUTO_INCREMENT`）、字段注释、`created_at` / `updated_at`、必要唯一索引与普通索引；
- [ ] 实体类（`com.example.api.entity`）与表结构一一对应，`id-type: auto`；
- [ ] 数据脚本可重复执行或明确仅初始化执行一次；
- [ ] 导入后校验：`SELECT COUNT(*) FROM ...` 确认 50+ 条数据与外键关联正常。
