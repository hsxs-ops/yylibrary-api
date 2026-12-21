-- ============================================================
-- data.sql —— 图书馆借阅平台初始数据脚本
-- 执行前提：先执行 schema.sql 建表，再执行本文件；详见 sql/README.md
-- 幂等性：FOREIGN_KEY_CHECKS=0 后 TRUNCATE 五张表，再按外键顺序 INSERT（显式 id）
-- ============================================================

SET NAMES utf8mb4;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE borrow_record;
TRUNCATE TABLE ebook;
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
-- 3. 图书（80 条，id 1-57、61-80 上架 / id 58-60 下架）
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
  (60, '9787000000060', '计算机等级考试指南',     '郑晓峰', '人民邮电出版社',         '2023-01-19', 10, NULL, 49.80,  'J区-10排-06架', '介绍计算机等级考试大纲、题型与备考路径。',                               2, 2, 0),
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
INSERT INTO ebook (id, book_id, ebook_code, format, language, genre, chapter_count, char_count, file_size, content_key, epub_key, source, status) VALUES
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


-- ------------------------------------------------------------
-- 5. 借阅记录（24 条，日期均为相对 NOW() 的整天偏移表达式）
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
-- 6. 导入后自检（SELECT 仅输出校验结果，不修改数据）
-- ------------------------------------------------------------
-- 6.1 行数校验：期望 sys_user=5、book_category=10、book=80、ebook=20、borrow_record=24
SELECT 'sys_user' AS table_name, COUNT(*) AS row_count FROM sys_user
UNION ALL
SELECT 'book_category', COUNT(*) FROM book_category
UNION ALL
SELECT 'book', COUNT(*) FROM book
UNION ALL
SELECT 'ebook', COUNT(*) FROM ebook
UNION ALL
SELECT 'borrow_record', COUNT(*) FROM borrow_record;

-- 6.2 库存自洽校验（契约要求：必须返回 0 行）
SELECT b.id FROM book b
WHERE b.available_stock <> b.total_stock - (
  SELECT COUNT(*) FROM borrow_record r WHERE r.book_id = b.id AND r.status = 'BORROWED'
);

-- 6.3 借阅状态分布：期望 BORROWED=9、RETURNED=15
SELECT status, COUNT(*) AS record_count FROM borrow_record GROUP BY status ORDER BY status;

-- 6.4 逾期未还记录数：期望 2
SELECT COUNT(*) AS overdue_borrowed_count FROM borrow_record
WHERE status = 'BORROWED' AND due_date < NOW();

-- 6.5 其它一致性校验（以下查询均必须返回 0 行）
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

-- (e) 电子书与图书对应关系（期望 0 行：20 本电子书均对应 book id 61-80，且存储 key 非空）
SELECT e.id FROM ebook e LEFT JOIN book b ON b.id = e.book_id
WHERE b.id IS NULL OR e.content_key = '' OR e.epub_key = '' OR e.book_id NOT BETWEEN 61 AND 80;
