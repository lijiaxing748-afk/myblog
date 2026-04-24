package com.myBlog.Dao;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 对话记忆实体类
 * 用于持久化存储 AI 与用户的对话历史
 */
@Data
@TableName("ai_conversation_memory")
public class AiConversationMemory {
    
    /**
     * 主键 ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户 ID
     */
    private Long userId;
    
    /**
     * 会话 ID
     */
    private String sessionId;
    
    /**
     * 消息角色（user/assistant/system）
     */
    private String role;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 消息令牌数（用于统计和限制上下文长度）
     */
    private Integer tokenCount;
    
    /**
     * 时间戳（用于排序）
     */
    private LocalDateTime timestamp;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
