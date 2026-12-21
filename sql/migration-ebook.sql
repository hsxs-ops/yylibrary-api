-- ============================================================
-- 增量迁移脚本：电子书功能（可在已有数据库上安全重复执行）
-- 适用：已执行过旧版 schema.sql / data.sql 的生产库，不 TRUNCATE 任何数据
-- 执行：
--   docker exec -i finalexam-db mysql -uroot -p"$MYSQL_ROOT_PASSWORD" final_exam < sql/migration-ebook.sql
-- ============================================================
SET NAMES utf8mb4;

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
-- 新增 20 本公版电子书对应的图书（id 61-80，INSERT IGNORE 不覆盖已有数据）
-- ------------------------------------------------------------
INSERT IGNORE INTO book (id, isbn, title, author, publisher, publish_date, category_id, cover_url, price, location, summary, total_stock, available_stock, status) VALUES
  (61, '9787000000061', '红楼梦', '曹雪芹', '人民文学出版社', '2018-01-01', 1, NULL, 59.70, 'E-01-01', '中国古典四大名著之首，以贾、史、王、薛四大家族的兴衰为背景，描绘了贾宝玉与林黛玉的爱情悲剧，展现封建社会的人情百态。Project Gutenberg 公版电子书（#24264），支持在线阅读。', 6, 6, 1),
  (62, '9787000000062', '西游记', '吴承恩', '人民文学出版社', '2018-01-01', 1, NULL, 49.70, 'E-01-02', '中国古典四大名著之一，讲述唐僧师徒四人西天取经、历经九九八十一难的神魔故事，想象奇崛、妙趣横生。Project Gutenberg 公版电子书（#23962），支持在线阅读。', 6, 6, 1),
  (63, '9787000000063', '三国演义', '罗贯中', '人民文学出版社', '2018-01-01', 1, NULL, 52.00, 'E-01-03', '中国古典四大名著之一，以东汉末年至西晋统一的历史为背景，演绎群雄逐鹿、谋略交锋的宏大画卷。Project Gutenberg 公版电子书（#23950），支持在线阅读。', 6, 6, 1),
  (64, '9787000000064', '水浒传', '施耐庵', '人民文学出版社', '2018-01-01', 1, NULL, 55.00, 'E-01-04', '中国古典四大名著之一，讲述北宋末年一百零八位好汉聚义梁山泊、替天行道的英雄传奇。Project Gutenberg 公版电子书（#23863），支持在线阅读。', 6, 6, 1),
  (65, '9787000000065', '聊斋志异', '蒲松龄', '中华书局', '2019-06-01', 1, NULL, 46.00, 'E-01-05', '清代文言短篇小说集，借花妖狐魅、神鬼怪异之事讽喻世情，文笔瑰丽，是中国志怪小说的巅峰之作。Project Gutenberg 公版电子书（#51828），支持在线阅读。', 5, 5, 1),
  (66, '9787000000066', '诗经', '佚名', '中华书局', '2019-03-01', 1, NULL, 38.00, 'E-01-06', '中国最早的一部诗歌总集，收录西周至春秋时期的诗歌三百余篇，奠定中国诗歌赋比兴的传统。Project Gutenberg 公版电子书（#23873），支持在线阅读。', 5, 5, 1),
  (67, '9787000000067', '论语', '孔子及其弟子', '中华书局', '2019-03-01', 6, NULL, 32.00, 'E-02-01', '儒家经典，由孔子弟子及再传弟子编纂，记录孔子及其弟子的言行，是理解中国传统思想的核心文本。Project Gutenberg 公版电子书（#23839），支持在线阅读。', 5, 5, 1),
  (68, '9787000000068', '牡丹亭', '汤显祖', '人民文学出版社', '2020-01-01', 1, NULL, 36.00, 'E-01-07', '明代戏曲家汤显祖的代表作，讲述杜丽娘与柳梦梅生死离合的爱情故事，文辞绮丽，被誉为“临川四梦”之首。Project Gutenberg 公版电子书（#23849），支持在线阅读。', 4, 4, 1),
  (69, '9787000000069', '了不起的盖茨比', '弗朗西斯·斯科特·菲茨杰拉德', '译林出版社', '2021-05-01', 1, NULL, 39.00, 'E-03-01', '美国作家菲茨杰拉德的代表作，以 Jazz Age 为背景，讲述神秘富豪盖茨比对旧梦的执着追求与幻灭，被誉为美国文学的经典。Project Gutenberg 公版电子书（#64317），支持在线阅读。', 5, 5, 1),
  (70, '9787000000070', '罪与罚', '费奥多尔·陀思妥耶夫斯基', '上海译文出版社', '2020-08-01', 1, NULL, 68.00, 'E-03-02', '俄国作家陀思妥耶夫斯基的长篇杰作，描写穷大学生拉斯柯尔尼科夫杀人后的心理煎熬与精神救赎，深刻拷问人性与道德。Project Gutenberg 公版电子书（#2554），支持在线阅读。', 5, 5, 1),
  (71, '9787000000071', '简·爱', '夏洛蒂·勃朗特', '上海译文出版社', '2018-06-01', 1, NULL, 58.00, 'E-03-03', '英国作家夏洛蒂·勃朗特的代表作，讲述孤女简·爱在逆境中追求自尊、独立与真爱的成长历程，是女性文学的经典。Project Gutenberg 公版电子书（#1260），支持在线阅读。', 5, 5, 1),
  (72, '9787000000072', '白鲸', '赫尔曼·梅尔维尔', '上海译文出版社', '2020-10-01', 1, NULL, 78.00, 'E-03-04', '美国作家梅尔维尔的海洋史诗，以捕鲸船长亚哈追猎白鲸的执念为主线，交织航海、哲理与象征，是世界文学的不朽名篇。Project Gutenberg 公版电子书（#2701），支持在线阅读。', 4, 4, 1),
  (73, '9787000000073', '奥德赛', '荷马', '人民文学出版社', '2019-09-01', 1, NULL, 56.00, 'E-03-05', '古希腊诗人荷马创作的史诗，叙述英雄奥德修斯在特洛伊战争后十年漂泊返乡的历险，是西方文学的源头之一。Project Gutenberg 公版电子书（#1727），支持在线阅读。', 4, 4, 1),
  (74, '9787000000074', '哈姆雷特', '威廉·莎士比亚', '人民文学出版社', '2018-11-01', 1, NULL, 35.00, 'E-03-06', '莎士比亚最负盛名的悲剧，讲述丹麦王子哈姆雷特为父复仇过程中的犹疑、思辨与毁灭，是西方戏剧的巅峰之作。Project Gutenberg 公版电子书（#1122），支持在线阅读。', 5, 5, 1),
  (75, '9787000000075', '玩偶之家', '亨利克·易卜生', '人民文学出版社', '2019-04-01', 1, NULL, 29.00, 'E-03-07', '挪威剧作家易卜生的社会问题剧代表作，通过娜拉的觉醒与出走，探讨婚姻、家庭与女性解放，影响深远。Project Gutenberg 公版电子书（#2542），支持在线阅读。', 4, 4, 1),
  (76, '9787000000076', '爱丽丝漫游奇境记', '刘易斯·卡罗尔', '译林出版社', '2021-01-01', 1, NULL, 28.00, 'E-03-08', '英国作家刘易斯·卡罗尔的经典童话，讲述小女孩爱丽丝坠入兔子洞后的奇幻冒险，充满想象力与文字游戏。Project Gutenberg 公版电子书（#11），支持在线阅读。', 5, 5, 1),
  (77, '9787000000077', '格林童话', '雅各布·格林、威廉·格林', '译林出版社', '2020-05-01', 1, NULL, 45.00, 'E-03-09', '德国格林兄弟搜集整理的民间童话集，收录《白雪公主》《灰姑娘》等经典故事，是世界儿童文学的瑰宝。Project Gutenberg 公版电子书（#2591），支持在线阅读。', 4, 4, 1),
  (78, '9787000000078', '福尔摩斯探案集', '阿瑟·柯南·道尔', '群众出版社', '2019-07-01', 1, NULL, 49.00, 'E-03-10', '英国作家柯南·道尔创作的侦探短篇集，塑造了睿智冷静的侦探福尔摩斯与搭档华生，开创侦探文学的典范。Project Gutenberg 公版电子书（#1661），支持在线阅读。', 5, 5, 1),
  (79, '9787000000079', '都柏林人', '詹姆斯·乔伊斯', '上海译文出版社', '2021-03-01', 1, NULL, 42.00, 'E-03-11', '爱尔兰作家乔伊斯的短篇小说集，以都柏林市民的日常片段勾勒城市的精神图景，是现代主义短篇小说的里程碑。Project Gutenberg 公版电子书（#2814），支持在线阅读。', 4, 4, 1),
  (80, '9787000000080', '世界大战', '赫伯特·乔治·威尔斯', '译林出版社', '2020-12-01', 1, NULL, 36.00, 'E-03-12', '英国作家威尔斯开创性的科幻小说，描写火星人入侵地球、人类文明瀕临毁灭的战争，是科幻文学的先驱之作。Project Gutenberg 公版电子书（#36），支持在线阅读。', 5, 5, 1);

-- ------------------------------------------------------------
-- 4. 电子书资源（20 本，id 1-20，book_id 61-80）
-- ------------------------------------------------------------
INSERT IGNORE INTO ebook (id, book_id, ebook_code, format, language, genre, chapter_count, char_count, file_size, content_key, epub_key, source, status) VALUES
  (1, 61, 'pg24264_hong-lou-meng', 'EPUB', 'zh', '长篇小说（世情）', 48, 730698, 1151583, 'ebooks/content/pg24264_hong-lou-meng.json', 'ebooks/epub/pg24264_hong-lou-meng.epub', 'Project Gutenberg #24264', 1),
  (2, 62, 'pg23962_xi-you-ji', 'EPUB', 'zh', '长篇小说（神魔）', 99, 629797, 1147790, 'ebooks/content/pg23962_xi-you-ji.json', 'ebooks/epub/pg23962_xi-you-ji.epub', 'Project Gutenberg #23962', 1),
  (3, 63, 'pg23950_san-guo-yan-yi', 'EPUB', 'zh', '长篇小说（历史演义）', 109, 545029, 974419, 'ebooks/content/pg23950_san-guo-yan-yi.json', 'ebooks/epub/pg23950_san-guo-yan-yi.epub', 'Project Gutenberg #23950', 1),
  (4, 64, 'pg23863_shui-hu-zhuan', 'EPUB', 'zh', '长篇小说（英雄传奇）', 72, 445862, 801470, 'ebooks/content/pg23863_shui-hu-zhuan.json', 'ebooks/epub/pg23863_shui-hu-zhuan.epub', 'Project Gutenberg #23863', 1),
  (5, 65, 'pg51828_liao-zhai-zhi-yi', 'EPUB', 'zh', '短篇小说（文言志怪）', 409, 459487, 856444, 'ebooks/content/pg51828_liao-zhai-zhi-yi.json', 'ebooks/epub/pg51828_liao-zhai-zhi-yi.epub', 'Project Gutenberg #51828', 1),
  (6, 66, 'pg23873_shi-jing', 'EPUB', 'zh', '诗歌（先秦）', 4, 43221, 123013, 'ebooks/content/pg23873_shi-jing.json', 'ebooks/epub/pg23873_shi-jing.epub', 'Project Gutenberg #23873', 1),
  (7, 67, 'pg23839_lun-yu', 'EPUB', 'zh', '哲学散文（语录体）', 20, 23721, 88364, 'ebooks/content/pg23839_lun-yu.json', 'ebooks/epub/pg23839_lun-yu.epub', 'Project Gutenberg #23839', 1),
  (8, 68, 'pg23849_mu-dan-ting', 'EPUB', 'zh', '戏曲（昆曲）', 19, 58392, 153077, 'ebooks/content/pg23849_mu-dan-ting.json', 'ebooks/epub/pg23849_mu-dan-ting.epub', 'Project Gutenberg #23849', 1),
  (9, 69, 'pg64317_liao-bu-qi-de-gai-ci-bi', 'EPUB', 'en', '长篇小说（现代主义）', 10, 266350, 358126, 'ebooks/content/pg64317_liao-bu-qi-de-gai-ci-bi.json', 'ebooks/epub/pg64317_liao-bu-qi-de-gai-ci-bi.epub', 'Project Gutenberg #64317', 1),
  (10, 70, 'pg2554_zui-yu-fa', 'EPUB', 'en', '长篇小说（心理现实主义）', 43, 1130167, 783683, 'ebooks/content/pg2554_zui-yu-fa.json', 'ebooks/epub/pg2554_zui-yu-fa.epub', 'Project Gutenberg #2554', 1),
  (11, 71, 'pg1260_jian-ai', 'EPUB', 'en', '长篇小说（女性成长）', 40, 1016562, 3089238, 'ebooks/content/pg1260_jian-ai.json', 'ebooks/epub/pg1260_jian-ai.epub', 'Project Gutenberg #1260', 1),
  (12, 72, 'pg2701_bai-jing', 'EPUB', 'en', '长篇小说（海洋史诗）', 138, 1192641, 722877, 'ebooks/content/pg2701_bai-jing.json', 'ebooks/epub/pg2701_bai-jing.epub', 'Project Gutenberg #2701', 1),
  (13, 73, 'pg1727_ao-de-sai', 'EPUB', 'en', '史诗（古希腊）', 28, 677402, 445799, 'ebooks/content/pg1727_ao-de-sai.json', 'ebooks/epub/pg1727_ao-de-sai.epub', 'Project Gutenberg #1727', 1),
  (14, 74, 'pg1122_ha-mu-lei-te', 'EPUB', 'en', '戏剧（悲剧）', 4, 162482, 351085, 'ebooks/content/pg1122_ha-mu-lei-te.json', 'ebooks/epub/pg1122_ha-mu-lei-te.epub', 'Project Gutenberg #1122', 1),
  (15, 75, 'pg2542_wan-ou-zhi-jia', 'EPUB', 'en', '戏剧（社会问题剧）', 3, 139806, 304594, 'ebooks/content/pg2542_wan-ou-zhi-jia.json', 'ebooks/epub/pg2542_wan-ou-zhi-jia.epub', 'Project Gutenberg #2542', 1),
  (16, 76, 'pg11_ai-li-si-man-you-qi-jing-ji', 'EPUB', 'en', '儿童文学（奇幻）', 13, 142647, 187953, 'ebooks/content/pg11_ai-li-si-man-you-qi-jing-ji.json', 'ebooks/epub/pg11_ai-li-si-man-you-qi-jing-ji.epub', 'Project Gutenberg #11', 1),
  (17, 77, 'pg2591_ge-lin-tong-hua', 'EPUB', 'en', '童话集', 63, 518345, 531404, 'ebooks/content/pg2591_ge-lin-tong-hua.json', 'ebooks/epub/pg2591_ge-lin-tong-hua.epub', 'Project Gutenberg #2591', 1),
  (18, 78, 'pg1661_fu-er-mo-si-tan-an-ji', 'EPUB', 'en', '侦探小说（短篇集）', 15, 559000, 378479, 'ebooks/content/pg1661_fu-er-mo-si-tan-an-ji.json', 'ebooks/epub/pg1661_fu-er-mo-si-tan-an-ji.epub', 'Project Gutenberg #1661', 1),
  (19, 79, 'pg2814_du-bai-lin-ren', 'EPUB', 'en', '短篇小说集', 15, 366888, 331653, 'ebooks/content/pg2814_du-bai-lin-ren.json', 'ebooks/epub/pg2814_du-bai-lin-ren.epub', 'Project Gutenberg #2814', 1),
  (20, 80, 'pg36_shi-jie-da-zhan', 'EPUB', 'en', '科幻小说', 28, 336116, 291088, 'ebooks/content/pg36_shi-jie-da-zhan.json', 'ebooks/epub/pg36_shi-jie-da-zhan.epub', 'Project Gutenberg #36', 1);

-- 自检：期望图书总数 80、电子书 20
SELECT 'book' AS table_name, COUNT(*) AS row_count FROM book
UNION ALL SELECT 'ebook', COUNT(*) FROM ebook;
