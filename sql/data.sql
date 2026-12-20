-- ============================================================
-- data.sql —— 图书馆借阅平台初始数据脚本
-- 执行前提：先执行 schema.sql 建表，再执行本文件；详见 sql/README.md
-- 幂等性：FOREIGN_KEY_CHECKS=0 后 TRUNCATE 四张表，再按外键顺序 INSERT（显式 id）
-- ============================================================

SET NAMES utf8mb4;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE borrow_record;
TRUNCATE TABLE book;
TRUNCATE TABLE book_category;
TRUNCATE TABLE sys_user;
SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- 1. 用户（5 个测试账号；密码为 BCrypt 密文）
--    admin / Admin@123（LIBRARIAN）
--    reader01 / Reader@123、reader02 / Reader@123、reader03 / Reader@123（READER，status=1）
--    reader04 / Reader@123（READER，status=0 禁用）
-- ------------------------------------------------------------
INSERT INTO sys_user (id, username, password, real_name, phone, email, role, status) VALUES
  (1, 'admin',    '$2a$10$IFrgkFN9qsWffBoVF9d57Ogjid5uKNnOo0/mVMP7goxB4y/zAA2Gi', '系统管理员', NULL,           NULL,                   'LIBRARIAN', 1),
  (2, 'reader01', '$2a$10$zp7YRcI5hX7R2.Y0B2riC..yVgSZTR9E2CtMM2/.HNzxXs.JBQaiC', '林一舟',    '13800000001', 'reader01@example.com', 'READER',    1),
  (3, 'reader02', '$2a$10$zp7YRcI5hX7R2.Y0B2riC..yVgSZTR9E2CtMM2/.HNzxXs.JBQaiC', '陈晓雨',    '13800000002', 'reader02@example.com', 'READER',    1),
  (4, 'reader03', '$2a$10$zp7YRcI5hX7R2.Y0B2riC..yVgSZTR9E2CtMM2/.HNzxXs.JBQaiC', '赵子墨',    '13800000003', 'reader03@example.com', 'READER',    1),
  (5, 'reader04', '$2a$10$zp7YRcI5hX7R2.Y0B2riC..yVgSZTR9E2CtMM2/.HNzxXs.JBQaiC', '周雨桐',    '13800000004', 'reader04@example.com', 'READER',    0);

-- ------------------------------------------------------------
-- 2. 图书分类（10 条，sort 1-10）
-- ------------------------------------------------------------
INSERT INTO book_category (id, name, sort, remark) VALUES
  (1,  '文学',     1,  '小说、散文与诗歌'),
  (2,  '计算机',   2,  '编程、网络与软件工程'),
  (3,  '历史',     3,  '中外历史与考古'),
  (4,  '艺术',     4,  '绘画、音乐与设计'),
  (5,  '经济管理', 5,  '经济、管理与金融'),
  (6,  '哲学',     6,  '哲学思想与逻辑学'),
  (7,  '心理学',   7,  '心理学理论与应用'),
  (8,  '科普',     8,  '自然科学与科技普及'),
  (9,  '外语',     9,  '外语学习与语言研究'),
  (10, '教材教辅', 10, '高校教材与考试辅导');

-- ------------------------------------------------------------
-- 3. 图书（60 条，id 1-57 上架 / id 58-60 下架）
--    available_stock 均满足：total_stock - 该书 BORROWED 借阅记录数
-- ------------------------------------------------------------
INSERT INTO book (id, isbn, title, author, publisher, publish_date, category_id, cover_url, price, location, summary, total_stock, available_stock, status) VALUES
  (1,  '9787000000001', '晨雾里的渡口',           '林望舒', '春风文艺出版社',         '2017-03-12', 1,  NULL, 45.00,  'A区-1排-01架',  '一座南方渡口在三十年间的兴衰变迁，串起三代人的聚散离合。',               5, 4, 1),
  (2,  '9787000000002', '星河落在旧城墙',         '沈青禾', '人民文学出版社',         '2019-08-05', 1,  NULL, 52.80,  'A区-1排-02架',  '以古城修缮为线索，讲述一群年轻人守护故乡记忆的故事。',                   1, 0, 1),
  (3,  '9787000000003', '长街灯火',               '顾南枝', '上海文艺出版社',         '2016-11-20', 1,  NULL, 39.80,  'A区-1排-03架',  '深夜长街上的小面馆，映照出普通人彼此的温暖与坚持。',                     4, 4, 1),
  (4,  '9787000000004', '风从北岸来',             '陆知远', '作家出版社',             '2020-06-18', 1,  NULL, 46.50,  'A区-1排-04架',  '一次返乡之旅揭开旧日往事，也带来重新出发的勇气。',                       2, 2, 1),
  (5,  '9787000000005', '纸上山河',               '苏叶',   '长江文艺出版社',         '2018-04-09', 1,  NULL, 58.00,  'A区-1排-05架',  '以书信与游记交织，勾勒作者心中的山川与人间。',                           6, 6, 1),
  (6,  '9787000000006', '暮色里的信',             '温以宁', '浙江文艺出版社',         '2021-09-30', 1,  NULL, 42.00,  'A区-1排-06架',  '一封迟到十年的信，让两代人的青春在暮色中重逢。',                         3, 3, 1),
  (7,  '9787000000007', 'Java 编程从入门到实践',  '陈嘉树', '机械工业出版社',         '2022-01-15', 2,  NULL, 89.00,  'B区-2排-01架',  '从语言基础到项目实战，系统讲解 Java 面向对象编程。',                     8, 7, 1),
  (8,  '9787000000008', '深入理解数据库内核',     '周启明', '电子工业出版社',         '2021-05-22', 2,  NULL, 108.00, 'B区-2排-02架',  '剖析存储引擎、事务与查询优化的底层实现原理。',                           1, 0, 1),
  (9,  '9787000000009', 'Spring 应用开发实战',    '韩立诚', '人民邮电出版社',         '2023-02-10', 2,  NULL, 79.80,  'B区-2排-03架',  '结合真实案例讲解 Spring Boot Web 应用的完整开发流程。',                  5, 5, 1),
  (10, '9787000000010', '算法思维导论',           '赵一鸣', '清华大学出版社',         '2020-10-08', 2,  NULL, 69.00,  'B区-2排-04架',  '用生活化示例培养算法思维，覆盖常见数据结构与算法。',                     3, 3, 1),
  (11, '9787000000011', '前端工程化实践',         '唐若溪', '电子工业出版社',         '2022-07-19', 2,  NULL, 85.50,  'B区-2排-05架',  '从构建工具到组件化开发，总结现代前端工程实践。',                         4, 4, 1),
  (12, '9787000000012', 'Linux 系统运维指南',     '罗景行', '机械工业出版社',         '2019-12-03', 2,  NULL, 98.00,  'B区-2排-06架',  '面向运维新手的命令行、服务管理与故障排查手册。',                         2, 2, 1),
  (13, '9787000000013', '大明海疆纪事',           '郑怀安', '中华书局',               '2018-03-25', 3,  NULL, 68.00,  'C区-3排-01架',  '梳理明代海防与海上贸易的历史脉络。',                                     4, 3, 1),
  (14, '9787000000014', '丝路千年',               '何清源', '商务印书馆',             '2017-07-14', 3,  NULL, 56.00,  'C区-3排-02架',  '沿丝绸之路的驿站与商队，讲述东西方文明交流。',                           3, 3, 1),
  (15, '9787000000015', '宋代城市生活图鉴',       '孟晓林', '生活·读书·新知三联书店', '2020-11-11', 3,  NULL, 72.50,  'C区-3排-03架',  '从市井、饮食到节庆，还原宋代都城的日常生活。',                           5, 5, 1),
  (16, '9787000000016', '近代通商口岸变迁',       '徐伯川', '社会科学文献出版社',     '2016-05-30', 3,  NULL, 65.00,  'C区-3排-04架',  '以档案为依据，考察近代通商口岸的城市化进程。',                           2, 2, 1),
  (17, '9787000000017', '长城内外',               '高远舟', '北京大学出版社',         '2021-08-16', 3,  NULL, 59.80,  'C区-3排-05架',  '从边疆视角重新理解长城沿线的社会与文化。',                               4, 4, 1),
  (18, '9787000000018', '世界文明交流史',         '梁思齐', '商务印书馆',             '2019-01-07', 3,  NULL, 88.00,  'C区-3排-06架',  '以交流与互鉴为主线，概述世界主要文明的发展。',                           3, 3, 1),
  (19, '9787000000019', '色彩与构图基础',         '白雅琴', '中国青年出版社',         '2018-09-12', 4,  NULL, 48.00,  'D区-4排-01架',  '系统讲解色彩原理与画面构图的基础训练方法。',                             1, 0, 1),
  (20, '9787000000020', '中国山水画技法',         '墨舟',   '人民美术出版社',         '2017-02-18', 4,  NULL, 76.00,  'D区-4排-02架',  '从笔墨、皴法到章法，解析传统山水画技法。',                               2, 2, 1),
  (21, '9787000000021', '电影镜头语言解析',       '姜云帆', '北京联合出版公司',       '2021-06-21', 4,  NULL, 68.00,  'D区-4排-03架',  '通过经典片段分析镜头、景别与剪辑的表达作用。',                           4, 4, 1),
  (22, '9787000000022', '古典音乐聆听指南',       '盛晓岚', '上海音乐出版社',         '2019-10-15', 4,  NULL, 55.50,  'D区-4排-04架',  '按时期与体裁介绍古典音乐名作与聆听要点。',                               3, 3, 1),
  (23, '9787000000023', '建筑设计手绘表达',       '方启元', '中国建筑工业出版社',     '2022-03-08', 4,  NULL, 92.00,  'D区-4排-05架',  '以案例演示建筑方案草图与效果图的快速表达。',                             4, 4, 1),
  (24, '9787000000024', '摄影用光实践',           '林澄',   '人民邮电出版社',         '2020-12-24', 4,  NULL, 79.00,  'D区-4排-06架',  '讲解自然光与人造光的布光思路和实拍技巧。',                               5, 5, 1),
  (25, '9787000000025', '现代企业管理基础',       '钱知行', '中国人民大学出版社',     '2018-06-11', 5,  NULL, 52.00,  'E区-5排-01架',  '覆盖计划、组织、领导与控制的企业管理入门教材。',                         6, 5, 1),
  (26, '9787000000026', '宏观经济观察笔记',       '吴敬平', '中信出版社',             '2020-04-27', 5,  NULL, 62.00,  'E区-5排-02架',  '以通俗笔法解读宏观经济指标与政策变化。',                                 3, 3, 1),
  (27, '9787000000027', '供应链协同管理',         '陈立新', '机械工业出版社',         '2021-12-02', 5,  NULL, 78.00,  'E区-5排-03架',  '探讨采购、库存与物流环节的协同优化方法。',                               4, 4, 1),
  (28, '9787000000028', '品牌营销策划实务',       '许南乔', '清华大学出版社',         '2019-05-16', 5,  NULL, 58.80,  'E区-5排-04架',  '从市场调研到传播方案，完整呈现品牌策划流程。',                           5, 5, 1),
  (29, '9787000000029', '财务分析入门',           '谢文博', '东北财经大学出版社',     '2017-10-09', 5,  NULL, 49.00,  'E区-5排-05架',  '借助报表数据讲解企业偿债、营运与盈利能力分析。',                         3, 3, 1),
  (30, '9787000000030', '创业项目运营手册',       '邵远航', '电子工业出版社',         '2022-08-30', 5,  NULL, 69.90,  'E区-5排-06架',  '围绕产品、用户与现金流，给出创业项目落地建议。',                         2, 2, 1),
  (31, '9787000000031', '思维的边界',             '严思远', '商务印书馆',             '2016-08-19', 6,  NULL, 45.00,  'F区-6排-01架',  '从哲学与认知科学出发，讨论人类思维的局限与可能。',                       3, 2, 1),
  (32, '9787000000032', '伦理与日常选择',         '江守拙', '生活·读书·新知三联书店', '2019-02-26', 6,  NULL, 52.00,  'F区-6排-02架',  '结合生活情境分析功利、义务与美德伦理。',                                 4, 4, 1),
  (33, '9787000000033', '西方哲学简明读本',       '章牧之', '北京大学出版社',         '2018-12-06', 6,  NULL, 66.00,  'F区-6排-03架',  '按时代脉络介绍西方哲学的重要人物与命题。',                               2, 2, 1),
  (34, '9787000000034', '庄子今注今译',           '裴清和', '中华书局',               '2020-07-13', 6,  NULL, 88.00,  'F区-6排-04架',  '对《庄子》全文进行注释与白话翻译。',                                     5, 5, 1),
  (35, '9787000000035', '逻辑学导论',             '罗维森', '中国人民大学出版社',     '2021-04-01', 6,  NULL, 74.00,  'F区-6排-05架',  '系统介绍命题逻辑、谓词逻辑与论证评估。',                                 3, 3, 1),
  (36, '9787000000036', '思辨与表达',             '程若谷', '华东师范大学出版社',     '2022-09-22', 6,  NULL, 49.80,  'F区-6排-06架',  '训练结构化思考与清晰表达的实用方法。',                                   4, 4, 1),
  (37, '9787000000037', '日常心理学入门',         '叶舒然', '人民邮电出版社',         '2020-03-17', 7,  NULL, 56.00,  'G区-7排-01架',  '用生活案例解释情绪、记忆与行为背后的心理机制。',                         5, 4, 1),
  (38, '9787000000038', '情绪的自我调节',         '邓安宁', '中信出版社',             '2021-01-28', 7,  NULL, 62.80,  'G区-7排-02架',  '介绍识别情绪与缓解压力的科学方法。',                                     4, 4, 1),
  (39, '9787000000039', '认知偏差探秘',           '秦思睿', '浙江大学出版社',         '2019-06-04', 7,  NULL, 58.00,  'G区-7排-03架',  '盘点常见认知偏差及其对决策的影响。',                                     2, 2, 1),
  (40, '9787000000040', '人际沟通的心理学',       '沈沐阳', '北京联合出版公司',       '2018-02-14', 7,  NULL, 48.00,  'G区-7排-04架',  '从倾听、共情到冲突化解，提升日常沟通质量。',                             3, 3, 1),
  (41, '9787000000041', '儿童发展心理学',         '苏婉清', '华东师范大学出版社',     '2017-09-25', 7,  NULL, 72.00,  'G区-7排-05架',  '概述儿童认知、语言与社会性的发展阶段。',                                 4, 4, 1),
  (42, '9787000000042', '专注力训练手册',         '于晨曦', '电子工业出版社',         '2022-05-12', 7,  NULL, 54.50,  'G区-7排-06架',  '提供可操作的注意力管理与专注力训练方案。',                               6, 6, 1),
  (43, '9787000000043', '宇宙的尺度',             '郝远山', '科学出版社',             '2019-11-05', 8,  NULL, 88.00,  'H区-8排-01架',  '从微观粒子到星系团，纵览宇宙的时空尺度。',                               3, 3, 1),
  (44, '9787000000044', '生命的化学密码',         '蒋雪松', '人民邮电出版社',         '2020-08-20', 8,  NULL, 76.00,  'H区-8排-02架',  '解读 DNA、蛋白质与细胞代谢中的化学原理。',                               4, 4, 1),
  (45, '9787000000045', '地球气候简史',           '武清野', '科普出版社',             '2018-04-30', 8,  NULL, 68.50,  'H区-8排-03架',  '回顾地球气候演变，理解当代气候变化背景。',                               2, 2, 1),
  (46, '9787000000046', '人工智能通识',           '冯启航', '清华大学出版社',         '2023-03-09', 8,  NULL, 79.00,  'H区-8排-04架',  '介绍机器学习、神经网络与生成式人工智能基础。',                           6, 6, 1),
  (47, '9787000000047', '数学之美浅谈',           '孔令仪', '科学出版社',             '2017-12-18', 8,  NULL, 52.00,  'H区-8排-05架',  '从黄金分割到概率统计，感受数学的现实之美。',                             3, 3, 1),
  (48, '9787000000048', '量子世界漫游',           '曹景天', '湖南科学技术出版社',     '2021-10-26', 8,  NULL, 64.00,  'H区-8排-06架',  '以思想实验和故事带你走进量子力学。',                                     4, 4, 1),
  (49, '9787000000049', '新编大学英语语法',       '顾雪梅', '外语教学与研究出版社',   '2018-07-02', 9,  NULL, 56.00,  'I区-9排-01架',  '结合大量例句系统梳理大学英语核心语法。',                                 5, 5, 1),
  (50, '9787000000050', '英语写作进阶',           '林可薇', '上海外语教育出版社',     '2020-09-14', 9,  NULL, 48.00,  'I区-9排-02架',  '从段落结构到学术写作，逐步提升英语写作能力。',                           3, 3, 1),
  (51, '9787000000051', '日语五十音速成',         '田川静', '大连理工大学出版社',     '2019-03-21', 9,  NULL, 39.80,  'I区-9排-03架',  '用联想记忆与书写练习快速掌握日语五十音。',                               4, 4, 1),
  (52, '9787000000052', '法语日常会话',           '白若琳', '外语教学与研究出版社',   '2021-11-08', 9,  NULL, 45.00,  'I区-9排-04架',  '覆盖问候、购物、出行等场景的法语会话手册。',                             2, 2, 1),
  (53, '9787000000053', '跨文化交际导论',         '崔思远', '北京大学出版社',         '2017-06-15', 9,  NULL, 58.00,  'I区-9排-05架',  '分析文化差异对沟通方式与商务往来的影响。',                               3, 3, 1),
  (54, '9787000000054', '英语新闻阅读技巧',       '温子涵', '上海外语教育出版社',     '2022-12-01', 9,  NULL, 52.50,  'I区-9排-06架',  '讲解新闻英语的词汇特点、句式结构与阅读策略。',                           4, 4, 1),
  (55, '9787000000055', '高等数学同步辅导',       '李慕白', '高等教育出版社',         '2020-02-10', 10, NULL, 62.00,  'J区-10排-01架', '配套高等数学教材的知识梳理与习题详解。',                                 8, 8, 1),
  (56, '9787000000056', '大学物理学习指导',       '张明哲', '高等教育出版社',         '2019-08-23', 10, NULL, 58.00,  'J区-10排-02架', '归纳大学物理重点难点并提供典型例题解析。',                               6, 6, 1),
  (57, '9787000000057', '线性代数习题精解',       '王雪迎', '清华大学出版社',         '2021-03-30', 10, NULL, 45.00,  'J区-10排-03架', '精选线性代数习题，讲解矩阵与向量空间解题思路。',                         5, 5, 1),
  (58, '9787000000058', '概率论与数理统计辅导',   '刘正阳', '中国人民大学出版社',     '2018-11-12', 10, NULL, 52.00,  'J区-10排-04架', '梳理概率论与数理统计的核心概念与解题方法。',                             4, 4, 0),
  (59, '9787000000059', '大学英语四级真题解析',   '孙嘉禾', '外语教学与研究出版社',   '2022-06-06', 10, NULL, 66.00,  'J区-10排-05架', '汇编历年四级真题，分题型总结应试技巧。',                                 3, 3, 0),
  (60, '9787000000060', '计算机等级考试指南',     '郑晓峰', '人民邮电出版社',         '2023-01-19', 10, NULL, 49.80,  'J区-10排-06架', '介绍计算机等级考试大纲、题型与备考路径。',                               2, 2, 0);

-- ------------------------------------------------------------
-- 4. 借阅记录（24 条，日期均为相对 NOW() 的整天偏移表达式）
--    BORROWED 9 条：reader01 2（1 逾期 / 1 未到期）、reader02 2（1 逾期 / 1 未到期且续借 1 次）、
--                   reader03 5（全部未到期，演示借阅上限）
--    RETURNED 15 条：11 条正常归还（fine=0.00，含 1 条续借后正常归还）+ 4 条逾期归还
--                   （逾期 1 / 2 / 3 / 8 天，fine 0.50 / 1.00 / 1.50 / 4.00）
--    due_date = borrow_date + 30 天 + 14 天 × renew_count
-- ------------------------------------------------------------
INSERT INTO borrow_record (id, user_id, book_id, borrow_date, due_date, return_date, status, renew_count, fine) VALUES
  -- BORROWED：reader01（user_id=2）
  (1,  2, 1,  DATE_SUB(NOW(), INTERVAL 45 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 45 DAY), INTERVAL 30 DAY), NULL, 'BORROWED', 0, 0.00),
  (2,  2, 2,  DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 10 DAY), INTERVAL 30 DAY), NULL, 'BORROWED', 0, 0.00),
  -- BORROWED：reader02（user_id=3）
  (3,  3, 7,  DATE_SUB(NOW(), INTERVAL 50 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 50 DAY), INTERVAL 30 DAY), NULL, 'BORROWED', 0, 0.00),
  (4,  3, 8,  DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 20 DAY), INTERVAL 44 DAY), NULL, 'BORROWED', 1, 0.00),
  -- BORROWED：reader03（user_id=4，5 条全部未到期）
  (5,  4, 13, DATE_SUB(NOW(), INTERVAL 5 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY),  INTERVAL 30 DAY), NULL, 'BORROWED', 0, 0.00),
  (6,  4, 19, DATE_SUB(NOW(), INTERVAL 8 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 8 DAY),  INTERVAL 30 DAY), NULL, 'BORROWED', 0, 0.00),
  (7,  4, 25, DATE_SUB(NOW(), INTERVAL 12 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL 30 DAY), NULL, 'BORROWED', 0, 0.00),
  (8,  4, 31, DATE_SUB(NOW(), INTERVAL 15 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 15 DAY), INTERVAL 30 DAY), NULL, 'BORROWED', 0, 0.00),
  (9,  4, 37, DATE_SUB(NOW(), INTERVAL 3 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY),  INTERVAL 30 DAY), NULL, 'BORROWED', 0, 0.00),
  -- RETURNED：reader01（user_id=2，6 条）
  (10, 2, 3,  DATE_SUB(NOW(), INTERVAL 80 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 80 DAY),  INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 55 DAY),  'RETURNED', 0, 0.00),
  (11, 2, 4,  DATE_SUB(NOW(), INTERVAL 100 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 100 DAY), INTERVAL 44 DAY), DATE_SUB(NOW(), INTERVAL 60 DAY),  'RETURNED', 1, 0.00),
  (12, 2, 5,  DATE_SUB(NOW(), INTERVAL 70 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 70 DAY),  INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 39 DAY),  'RETURNED', 0, 0.50),
  (13, 2, 6,  DATE_SUB(NOW(), INTERVAL 60 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 60 DAY),  INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 35 DAY),  'RETURNED', 0, 0.00),
  (14, 2, 43, DATE_SUB(NOW(), INTERVAL 120 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 120 DAY), INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 95 DAY),  'RETURNED', 0, 0.00),
  (15, 2, 44, DATE_SUB(NOW(), INTERVAL 140 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 140 DAY), INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 115 DAY), 'RETURNED', 0, 0.00),
  -- RETURNED：reader02（user_id=3，4 条）
  (16, 3, 9,  DATE_SUB(NOW(), INTERVAL 90 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 90 DAY),  INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 65 DAY),  'RETURNED', 0, 0.00),
  (17, 3, 10, DATE_SUB(NOW(), INTERVAL 75 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 75 DAY),  INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 43 DAY),  'RETURNED', 0, 1.00),
  (18, 3, 11, DATE_SUB(NOW(), INTERVAL 65 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 65 DAY),  INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 40 DAY),  'RETURNED', 0, 0.00),
  (19, 3, 12, DATE_SUB(NOW(), INTERVAL 55 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 55 DAY),  INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 30 DAY),  'RETURNED', 0, 0.00),
  -- RETURNED：reader03（user_id=4，4 条）
  (20, 4, 14, DATE_SUB(NOW(), INTERVAL 85 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 85 DAY),  INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 60 DAY),  'RETURNED', 0, 0.00),
  (21, 4, 15, DATE_SUB(NOW(), INTERVAL 95 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 95 DAY),  INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 62 DAY),  'RETURNED', 0, 1.50),
  (22, 4, 16, DATE_SUB(NOW(), INTERVAL 50 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 50 DAY),  INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 25 DAY),  'RETURNED', 0, 0.00),
  (23, 4, 17, DATE_SUB(NOW(), INTERVAL 40 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 40 DAY),  INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 15 DAY),  'RETURNED', 0, 0.00),
  -- RETURNED：reader04（user_id=5，1 条历史逾期归还）
  (24, 5, 18, DATE_SUB(NOW(), INTERVAL 110 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 110 DAY), INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 72 DAY),  'RETURNED', 0, 4.00);

-- ------------------------------------------------------------
-- 5. 导入后自检（SELECT 仅输出校验结果，不修改数据）
-- ------------------------------------------------------------
-- 5.1 行数校验：期望 sys_user=5、book_category=10、book=60、borrow_record=24
SELECT 'sys_user' AS table_name, COUNT(*) AS row_count FROM sys_user
UNION ALL
SELECT 'book_category', COUNT(*) FROM book_category
UNION ALL
SELECT 'book', COUNT(*) FROM book
UNION ALL
SELECT 'borrow_record', COUNT(*) FROM borrow_record;

-- 5.2 库存自洽校验（契约要求：必须返回 0 行）
SELECT b.id FROM book b
WHERE b.available_stock <> b.total_stock - (
  SELECT COUNT(*) FROM borrow_record r WHERE r.book_id = b.id AND r.status = 'BORROWED'
);

-- 5.3 借阅状态分布：期望 BORROWED=9、RETURNED=15
SELECT status, COUNT(*) AS record_count FROM borrow_record GROUP BY status ORDER BY status;

-- 5.4 逾期未还记录数：期望 2
SELECT COUNT(*) AS overdue_borrowed_count FROM borrow_record
WHERE status = 'BORROWED' AND due_date < NOW();

-- 5.5 其它一致性校验（以下查询均必须返回 0 行）
-- (a) 库存越界
SELECT b.id FROM book b WHERE b.available_stock < 0 OR b.available_stock > b.total_stock;
-- (b) 某书在借数超过总库存
SELECT b.id FROM book b
WHERE (SELECT COUNT(*) FROM borrow_record r WHERE r.book_id = b.id AND r.status = 'BORROWED') > b.total_stock;
-- (c) 下架图书存在借阅记录（契约要求下架书无借阅记录）
SELECT b.id FROM book b
WHERE b.status = 0 AND EXISTS (SELECT 1 FROM borrow_record r WHERE r.book_id = b.id);
-- (d) 借阅记录引用非上架图书（契约要求只引用 id 1-57 上架图书）
SELECT r.id FROM borrow_record r JOIN book b ON b.id = r.book_id WHERE b.status <> 1;
