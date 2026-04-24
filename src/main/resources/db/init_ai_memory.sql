-- ====================================
-- AI 对话记忆表建表脚本
-- 用于持久化存储 AI 与用户的对话历史
-- ====================================

USE blog;

-- 创建 AI 对话记忆表（user_id 使用 BIGINT 与 user 表的 id 保持一致）
CREATE TABLE IF NOT EXISTS `ai_conversation_memory` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户 ID',
  `session_id` VARCHAR(100) NOT NULL COMMENT '会话 ID',
  `role` VARCHAR(20) NOT NULL COMMENT '消息角色（user/assistant/system）',
  `content` TEXT NOT NULL COMMENT '消息内容',
  `token_count` INT(11) DEFAULT NULL COMMENT '消息令牌数',
  `timestamp` DATETIME NOT NULL COMMENT '时间戳',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_timestamp` (`timestamp`),
  KEY `idx_user_timestamp` (`user_id`, `timestamp`),
  CONSTRAINT `fk_memory_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 对话记忆表';

-- 修改 messages 表的 user_id 为 BIGINT 类型（如果已存在该表）
-- ALTER TABLE `messages` MODIFY COLUMN `user_id` BIGINT(20) NOT NULL;

-- 插入测试数据（可选）
-- INSERT INTO `ai_conversation_memory` 
-- (`user_id`, `session_id`, `role`, `content`, `token_count`, `timestamp`) 
-- VALUES 
-- (1, 'test-session-001', 'user', '你好，AI 助手！', 5, NOW()),
-- (1, 'test-session-001', 'assistant', '你好！我是 AI 助手，有什么可以帮你的？', 15, NOW());
