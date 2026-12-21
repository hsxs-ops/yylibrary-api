# SQL 脚本说明

本目录存放图书馆借阅平台的数据库建表脚本与初始数据脚本，目标数据库为 **`final_exam`**（MySQL 8.0，InnoDB，utf8mb4 / utf8mb4_unicode_ci）。

## 文件

| 文件 | 作用 |
|------|------|
| `schema.sql` | 建表脚本：`sys_user`、`book_category`、`book`、`ebook`、`borrow_record` 五张表（含主键、唯一索引、普通索引、外键、字段注释） |
| `data.sql` | 初始数据脚本：5 个账号、10 个分类、80 本图书（含 20 本带电子书的公版名著）、20 条电子书资源、24 条借阅记录，末尾附带行数与一致性自检 SELECT |
| `migration-ebook.sql` | **增量迁移脚本**：在已上线的旧库上安全新增 `ebook` 表与 20 本电子书图书（`CREATE TABLE IF NOT EXISTS` + `INSERT IGNORE`，不清空任何现有数据）。新增电子书功能时执行此脚本即可 |

## 执行顺序（必须）

1. 先执行 `schema.sql` 建表（`CREATE TABLE IF NOT EXISTS`，表已存在时不会重复创建）；
2. 再执行 `data.sql` 导入初始数据（按 `sys_user → book_category → book → ebook → borrow_record` 外键顺序插入，全部显式指定 id）。

> **已有数据库升级（不重建）**：只需执行 `sql/migration-ebook.sql`，即可新增 `ebook` 表、20 本电子书图书与 20 条电子书资源记录，且不影响既有用户/借阅数据。

> 应用启动时**不会自动执行**本目录脚本（脚本不在 classpath 中），必须手工导入。

## 执行方式

### 方式一：Docker 容器（生产 / 服务器，容器名 `finalexam-db`）

在 `API/` 目录（`docker-compose.yml` 所在目录）下执行：

```bash
# 使用 compose 服务名 db + 业务账号导入（推荐，变量在容器内展开）
docker compose exec -T db sh -c 'mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE"' < sql/schema.sql
docker compose exec -T db sh -c 'mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE"' < sql/data.sql

# 或使用 root 账号 + 容器名直接导入（在服务器宿主机上执行）
docker exec -i finalexam-db mysql -uroot -p"$MYSQL_ROOT_PASSWORD" final_exam < sql/schema.sql
docker exec -i finalexam-db mysql -uroot -p"$MYSQL_ROOT_PASSWORD" final_exam < sql/data.sql

# 已有库升级电子书功能（新增 ebook 表 + 20 本书，不清理数据）
docker exec -i finalexam-db mysql -uroot -p"$MYSQL_ROOT_PASSWORD" final_exam < sql/migration-ebook.sql
```

> 说明：`docker compose exec -T db ...` 中的 `$MYSQL_USER` / `$MYSQL_PASSWORD` / `$MYSQL_DATABASE` 由容器内环境变量展开；若在宿主机 shell 中直接使用 `$MYSQL_ROOT_PASSWORD`，请先确认该变量已 export，或改用交互式 `-p` 输入密码。

### 方式二：本机 mysql 客户端（本地开发 / 手工部署）

```bash
# 1. 建库（Docker 部署时由 MYSQL_DATABASE 自动创建，可跳过）
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS final_exam DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 2. 建表
mysql -u finalexam -p final_exam < sql/schema.sql

# 3. 导入初始数据
mysql -u finalexam -p final_exam < sql/data.sql
```

## 幂等性说明

- `schema.sql`：使用 `CREATE TABLE IF NOT EXISTS`，可重复执行；不会删除或修改已存在的表。
- `data.sql`：文件头依次执行 `SET FOREIGN_KEY_CHECKS = 0` → `TRUNCATE borrow_record / book / book_category / sys_user` → `SET FOREIGN_KEY_CHECKS = 1` → 重新插入全部数据。**可重复执行且结果一致**（TRUNCATE 会重置自增，显式 id 保证每次导入后 id 稳定）。
- 注意：`data.sql` 会清空上述四张表的现有数据，仅用于初始化 / 重置演示环境，请勿在存有业务数据的库上随意执行。

## 测试账号（明文约定，库中只存 BCrypt 密文）

| id | 用户名 | 密码 | 角色 | status | 说明 |
|----|--------|------|------|--------|------|
| 1 | `admin` | `Admin@123` | `LIBRARIAN` | 1 | 系统管理员 |
| 2 | `reader01` | `Reader@123` | `READER` | 1 | 正常读者（2 条在借：1 条逾期 / 1 条未到期） |
| 3 | `reader02` | `Reader@123` | `READER` | 1 | 正常读者（2 条在借：1 条逾期 / 1 条续借未到期） |
| 4 | `reader03` | `Reader@123` | `READER` | 1 | 正常读者（5 条在借，用于演示借阅上限 5 本） |
| 5 | `reader04` | `Reader@123` | `READER` | 0 | 禁用账号（登录返回 1013） |

> 密码密文由 `new BCryptPasswordEncoder().encode(...)` 真实生成（60 位 `$2a$10$...`），同一明文可复用同一段密文；数据库中不存在明文密码。

## 初始数据规模

| 表 | 行数 | 说明 |
|----|------|------|
| `sys_user` | 5 | 1 管理员 + 4 读者（其中 1 个禁用） |
| `book_category` | 10 | id 1–10，sort 1–10 |
| `book` | 60 | id 1–57 上架（status=1），id 58–60 下架（status=0，无借阅记录、`available_stock=total_stock`）；ISBN 为 `9787000000001`–`9787000000060` |
| `borrow_record` | 24 | 9 条 `BORROWED`（含 2 条逾期未还、1 条续借）+ 15 条 `RETURNED`（11 条正常 + 4 条逾期归还，罚金 0.50 / 1.00 / 1.50 / 4.00） |

## 导入后自检

`data.sql` 末尾会输出以下校验结果，导入时请核对：

1. **行数**：`sys_user=5`、`book_category=10`、`book=60`、`borrow_record=24`；
2. **库存自洽**（必须返回 0 行）：`available_stock = total_stock - 该书 status='BORROWED' 的借阅记录数`；
3. **借阅状态分布**：`BORROWED=9`、`RETURNED=15`；
4. **逾期未还**：2 条；
5. 其它一致性检查（以下查询均须返回 0 行）：库存越界、在借数超总库存、下架图书存在借阅记录、借阅记录引用非上架图书。

## 字符集

- 数据库、数据表、连接统一 utf8mb4（排序规则 `utf8mb4_unicode_ci`）。
- `docker-compose.yml` 中 MySQL 已配置 `--character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci`。
- 每张表建表语句统一 `ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci`。
- JDBC 连接串已带 `useUnicode=true&characterEncoding=utf8`。
- 两个脚本开头均有 `SET NAMES utf8mb4;`，避免导入时中文乱码。
