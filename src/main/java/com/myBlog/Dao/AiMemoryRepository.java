package com.myBlog.Dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI 记忆数据访问接口
 */
@Mapper
public interface AiMemoryRepository extends BaseMapper<AiConversationMemory> {
    
    /**
     * 根据用户 ID 获取最近的对话记忆
     * @param userId 用户 ID
     * @param limit 限制条数
     * @return 对话记忆列表
     */
    List<AiConversationMemory> findRecentMemoriesByUserId(@Param("userId") Long userId, @Param("limit") int limit);
    
    /**
     * 根据会话 ID 获取对话记忆
     * @param sessionId 会话 ID
     * @return 对话记忆列表
     */
    List<AiConversationMemory> findMemoriesBySessionId(@Param("sessionId") String sessionId);
    
    /**
     * 根据用户 ID 和时间范围获取对话记忆
     * @param userId 用户 ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 对话记忆列表
     */
    List<AiConversationMemory> findMemoriesByUserIdAndTimeRange(
        @Param("userId") Long userId, 
        @Param("startTime") LocalDateTime startTime, 
        @Param("endTime") LocalDateTime endTime
    );
    
    /**
     * 删除指定会话的对话记忆
     * @param sessionId 会话 ID
     * @return 删除的记录数
     */
    int deleteBySessionId(@Param("sessionId") String sessionId);
    
    /**
     * 删除指定时间之前的对话记忆（用于清理过期数据）
     * @param beforeTime 时间阈值
     * @return 删除的记录数
     */
    int deleteMemoriesBeforeTime(@Param("beforeTime") LocalDateTime beforeTime);
}
