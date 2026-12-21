-- ============================================================
-- schema.sql —— 图书馆借阅平台数据库结构脚本
-- 数据库：final_exam（MySQL 8.0，InnoDB，utf8mb4 / utf8mb4_unicode_ci）
-- 执行顺序：先执行本文件，再执行 data.sql；详见 sql/README.md
-- 说明：脚本使用 CREATE TABLE IF NOT EXISTS，可重复执行（不会破坏已有表结构）
-- ============================================================

SET NAMES utf8mb4;

-- ------------------------------------------------------------
-- 1. 用户表 sys_user
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_user (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  username    VARCHAR(50)     NOT NULL                COMMENT '用户名（登录账号）',
  password      VARCHAR(100)    NOT NULL                COMMENT '密码（BCrypt 密文）',
  real_name   VARCHAR(50)     NULL                    COMMENT '真实姓名',
  phone       VARCHAR(20)     NULL                    COMMENT '手机号',
  email       VARCHAR(100)    NULL                    COMMENT '邮箱',
  role        VARCHAR(20)     NOT NULL DEFAULT 'READER' COMMENT '角色：READER 读者 / LIBRARIAN 管理员',
  status      TINYINT         NOT NULL DEFAULT 1      COMMENT '状态：1 正常 / 0 禁用',
  create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ------------------------------------------------------------
-- 2. 图书分类表 book_category
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS book_category (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  name        VARCHAR(50)     NOT NULL                COMMENT '分类名称',
  sort        INT             NOT NULL DEFAULT 0      COMMENT '排序值（越小越靠前）',
  remark      VARCHAR(200)    NULL                    COMMENT '备注',
  create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书分类表';

-- ------------------------------------------------------------
-- 3. 图书表 book
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS book (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  isbn            VARCHAR(20)     NOT NULL                COMMENT 'ISBN（13 位数字，唯一）',
  title           VARCHAR(200)    NOT NULL                COMMENT '书名',
  author          VARCHAR(100)    NULL                    COMMENT '作者',
  publisher       VARCHAR(100)    NULL                    COMMENT '出版社',
  publish_date    DATE            NULL                    COMMENT '出版日期',
  category_id     BIGINT UNSIGNED NOT NULL                COMMENT '分类 ID（book_category.id）',
  cover_url       VARCHAR(255)    NULL                    COMMENT '封面地址（外链，可为空）',
  price           DECIMAL(10,2)   NULL                    COMMENT '价格（元）',
  location        VARCHAR(50)     NULL                    COMMENT '馆藏位置',
  summary         TEXT            NULL                    COMMENT '内容简介',
  total_stock     INT             NOT NULL DEFAULT 1      COMMENT '总库存（册）',
  available_stock INT             NOT NULL DEFAULT 1      COMMENT '可借库存（册）',
  status          TINYINT         NOT NULL DEFAULT 1      COMMENT '状态：1 上架 / 0 下架',
  create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_isbn (isbn),
  KEY idx_title (title),
  KEY idx_category_id (category_id),
  CONSTRAINT fk_book_category FOREIGN KEY (category_id) REFERENCES book_category (id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书表';

-- ------------------------------------------------------------
-- 4. 电子书资源表 ebook
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS ebook (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  book_id       BIGINT UNSIGNED NOT NULL                COMMENT '关联图书 ID（book.id）',
  ebook_code    VARCHAR(64)     NOT NULL                COMMENT '资源编码（R2 对象文件名，不含扩展名）',
  format        VARCHAR(16)     NOT NULL DEFAULT 'EPUB' COMMENT '文件格式',
  language      VARCHAR(16)     NOT NULL DEFAULT 'zh'   COMMENT '语言：zh / en',
  genre         VARCHAR(64)     NULL                    COMMENT '题材分类',
  chapter_count INT             NOT NULL DEFAULT 0      COMMENT '章节数',
  char_count    INT             NOT NULL DEFAULT 0      COMMENT '正文字数（近似）',
  file_size     BIGINT          NOT NULL DEFAULT 0      COMMENT '原始 EPUB 字节数',
  content_key   VARCHAR(191)    NOT NULL                COMMENT 'R2 正文章节 JSON 对象 key',
  epub_key      VARCHAR(191)    NOT NULL                COMMENT 'R2 原始 EPUB 对象 key',
  source        VARCHAR(128)    NULL                    COMMENT '来源说明（如 Project Gutenberg #24264）',
  status        TINYINT         NOT NULL DEFAULT 1      COMMENT '状态：1 可阅读 / 0 停用',
  create_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_ebook_book (book_id),
  UNIQUE KEY uk_ebook_code (ebook_code),
  CONSTRAINT fk_ebook_book FOREIGN KEY (book_id) REFERENCES book (id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='电子书资源表';

-- ------------------------------------------------------------
-- 5. 借阅记录表 borrow_record
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS borrow_record (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_id     BIGINT UNSIGNED NOT NULL                COMMENT '借阅用户 ID（sys_user.id）',
  book_id     BIGINT UNSIGNED NOT NULL                COMMENT '图书 ID（book.id）',
  borrow_date DATETIME        NOT NULL                COMMENT '借出时间',
  due_date    DATETIME        NOT NULL                COMMENT '应还时间',
  return_date DATETIME        NULL                    COMMENT '归还时间（未归还为空）',
  status      VARCHAR(20)     NOT NULL DEFAULT 'BORROWED' COMMENT '状态：BORROWED 在借 / RETURNED 已归还（逾期为派生状态，不落库）',
  renew_count INT             NOT NULL DEFAULT 0      COMMENT '续借次数（最多 1 次）',
  fine        DECIMAL(10,2)   NOT NULL DEFAULT 0.00   COMMENT '罚金（元，0.5 元/天）',
  create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_status (user_id, status),
  KEY idx_book_id (book_id),
  KEY idx_due_date (due_date),
  CONSTRAINT fk_borrow_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_borrow_book FOREIGN KEY (book_id) REFERENCES book (id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='借阅记录表';
