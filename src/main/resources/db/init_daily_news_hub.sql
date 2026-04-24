-- ============================================
-- 新闻聚合平台数据库初始化脚本
-- 数据库: daily_news_hub
-- 创建时间: 2026-04-14
-- ============================================

-- 1. 创建数据库 (如果不存在)
CREATE DATABASE IF NOT EXISTS daily_news_hub CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE daily_news_hub;

-- 2. 新闻分类表 (存储：科技、财经、娱乐等)
CREATE TABLE `news_category` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) NOT NULL COMMENT '分类名称',
  `sort_order` int DEFAULT '0' COMMENT '展示排序权重',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='新闻分类表';

-- 3. 新闻主表 (存储：静态内容)
-- 优化点：增加了 unique_key 用于防止爬虫重复抓取，并对发布时间建立索引
CREATE TABLE `news_article` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `unique_key` varchar(128) NOT NULL COMMENT '第三方平台唯一标识(用于去重)',
  `title` varchar(255) NOT NULL COMMENT '新闻标题',
  `summary` text COMMENT '摘要/简述',
  `content` text COMMENT '新闻正文内容',
  `content_url` varchar(500) NOT NULL COMMENT '原文跳转链接',
  `cover_image` varchar(500) DEFAULT NULL COMMENT '封面图URL',
  `category_id` int DEFAULT NULL COMMENT '关联分类ID',
  `source_platform` varchar(50) DEFAULT NULL COMMENT '来源(微博, 知乎, 澎湃等)',
  `author` varchar(100) DEFAULT NULL COMMENT '作者/发布者',
  `publish_time` datetime DEFAULT NULL COMMENT '原文发布时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '逻辑删除(0:正常, 1:删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_unique_key` (`unique_key`), -- 强制去重索引
  KEY `idx_publish_time` (`publish_time`),    -- 提高按时间筛选效率
  KEY `idx_category` (`category_id`)          -- 提高按分类查询效率
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='新闻主表';

-- 4. 新闻热度动态表 (存储：实时指标)
-- 优化点：热度分值单独存放，并记录趋势情况
CREATE TABLE `news_hot_metrics` (
  `news_id` bigint NOT NULL COMMENT '关联news_article主键',
  `hot_value` int DEFAULT '0' COMMENT '原始热度数值',
  `hot_score` double DEFAULT '0' COMMENT '经过算法计算后的综合得分',
  `view_count` int DEFAULT '0' COMMENT '本站阅读量',
  `hot_trend` tinyint DEFAULT '0' COMMENT '趋势(1:上升, 0:持平, -1:下降)',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`news_id`),
  KEY `idx_hot_score` (`hot_score`) -- 关键：排行榜查询主要靠这个索引
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='新闻热度动态表';

-- 5. 插入一些基础分类测试数据
INSERT INTO `news_category` (`name`, `sort_order`) VALUES 
('头条', 10), 
('科技', 8), 
('财经', 7), 
('娱乐', 6), 
('体育', 5);

-- 6. 验证数据
SELECT * FROM news_category ORDER BY sort_order DESC;

-- ============================================
-- 说明：
-- 1. 所有表使用 InnoDB 引擎，支持事务
-- 2. 字符集统一使用 utf8mb4，支持 emoji 等特殊字符
-- 3. news_article 表的 unique_key 字段有唯一索引，防止重复抓取
-- 4. news_article 表的 is_deleted 字段用于逻辑删除
-- 5. news_hot_metrics 表的 hot_score 字段有索引，优化排行榜查询性能
-- ============================================
