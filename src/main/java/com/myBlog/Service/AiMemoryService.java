package com.myBlog.Service;

import com.myBlog.Dao.AiConversationMemory;
import com.myBlog.Dao.AiMemoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI 记忆管理服务
 * 负责对话记忆的持久化、检索和管理
 */
@Service
@Slf4j
public class AiMemoryService {
    
    @Autowired
    private AiMemoryRepository aiMemoryRepository;
    
    /**
     * 保存对话记忆
     * @param userId 用户 ID
     * @param sessionId 会话 ID
     * @param role 角色（user/assistant/system）
     * @param content 内容
     * @return 保存的记忆对象
     */
    @Transactional
    public AiConversationMemory saveMemory(Long userId, String sessionId, String role, String content) {
        AiConversationMemory memory = new AiConversationMemory();
        memory.setUserId(userId);
        memory.setSessionId(sessionId);
        memory.setRole(role);
        memory.setContent(content);
        memory.setTimestamp(LocalDateTime.now());
        memory.setCreatedAt(LocalDateTime.now());
        memory.setUpdatedAt(LocalDateTime.now());
        
        // 估算 token 数（简单按字符数计算，实际应该用 tokenizer）
        memory.setTokenCount(estimateTokenCount(content));
        
        aiMemoryRepository.insert(memory);
        log.debug("保存 AI 记忆：userId={}, sessionId={}, role={}, tokenCount={}", 
                  userId, sessionId, role, memory.getTokenCount());
        
        return memory;
    }
    
    /**
     * 获取用户最近的对话记忆
     * @param userId 用户 ID
     * @param limit 限制条数
     * @return 对话记忆列表
     */
    public List<AiConversationMemory> getRecentMemories(Long userId, int limit) {
        List<AiConversationMemory> memories = aiMemoryRepository.findRecentMemoriesByUserId(userId, limit);
        log.debug("获取用户 {} 的最近 {} 条记忆，实际返回 {} 条", userId, limit, memories.size());
        return memories;
    }
    
    /**
     * 获取指定会话的对话记忆
     * @param sessionId 会话 ID
     * @return 对话记忆列表
     */
    public List<AiConversationMemory> getSessionMemories(String sessionId) {
        List<AiConversationMemory> memories = aiMemoryRepository.findMemoriesBySessionId(sessionId);
        log.debug("获取会话 {} 的记忆，共 {} 条", sessionId, memories.size());
        return memories;
    }
    
    /**
     * 获取用户在指定时间范围内的对话记忆
     * @param userId 用户 ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 对话记忆列表
     */
    public List<AiConversationMemory> getMemoriesByTimeRange(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        List<AiConversationMemory> memories = aiMemoryRepository.findMemoriesByUserIdAndTimeRange(userId, startTime, endTime);
        log.debug("获取用户 {} 在 {} 到 {} 之间的记忆，共 {} 条", userId, startTime, endTime, memories.size());
        return memories;
    }
    
    /**
     * 删除指定会话的所有对话记忆
     * @param sessionId 会话 ID
     * @return 是否删除成功
     */
    @Transactional
    public boolean deleteSessionMemories(String sessionId) {
        int deleted = aiMemoryRepository.deleteBySessionId(sessionId);
        log.info("删除会话 {} 的记忆，共删除 {} 条记录", sessionId, deleted);
        return deleted > 0;
    }
    
    /**
     * 清理过期的对话记忆
     * @param daysToKeep 保留天数
     * @return 清理的记录数
     */
    @Transactional
    public int cleanupExpiredMemories(int daysToKeep) {
        LocalDateTime threshold = LocalDateTime.now().minusDays(daysToKeep);
        int deleted = aiMemoryRepository.deleteMemoriesBeforeTime(threshold);
        log.info("清理过期记忆，保留{}天，共删除{}条记录", daysToKeep, deleted);
        return deleted;
    }
    
    /**
     * 估算文本的 token 数量
     * 注意：这是一个简化的估算方法，实际应该使用 OpenAI 的 tokenizer
     * @param text 文本内容
     * @return 估算的 token 数
     */
    private int estimateTokenCount(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        // 简单估算：英文按空格分割，中文按字符计算
        String[] words = text.split("\\s+");
        return words.length;
    }
}
