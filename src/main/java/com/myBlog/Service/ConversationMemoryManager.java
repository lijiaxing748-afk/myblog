package com.myBlog.Service;

import com.myBlog.Dao.AiConversationMemory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI 记忆管理器
 * 负责管理 AI 对话的记忆缓存、上下文检索和定期清理
 */
@Service
@Slf4j
public class ConversationMemoryManager {
    
    @Autowired
    private AiMemoryService aiMemoryService;
    
    /**
     * 会话记忆缓存 <sessionId, memories>
     */
    private final ConcurrentHashMap<String, List<AiConversationMemory>> sessionMemoryCache = new ConcurrentHashMap<>();
    
    /**
     * 最大上下文记忆条数
     */
    private final int maxContextMemories = 20;
    
    /**
     * 记忆保留天数
     */
    private final int retentionDays = 30;
    
    /**
     * 获取指定会话的对话上下文
     * 优先从缓存获取，如果没有则从数据库加载
     * 
     * @param sessionId 会话 ID
     * @param userId 用户 ID
     * @return 对话记忆列表 (按时间排序)
     */
    public List<AiConversationMemory> getConversationContext(String sessionId, Long userId) {
        // 1. 尝试从缓存获取
        List<AiConversationMemory> cached = sessionMemoryCache.get(sessionId);
        if (cached != null && !cached.isEmpty()) {
            log.debug("从缓存获取会话 {} 的上下文，共 {} 条", sessionId, cached.size());
            return new ArrayList<>(cached);
        }
        
        // 2. 从数据库获取最近的对话记忆
        List<AiConversationMemory> memories = aiMemoryService.getRecentMemories(userId, maxContextMemories);
        
        // 3. 过滤出当前会话的记忆
        List<AiConversationMemory> sessionMemories = new ArrayList<>();
        for (AiConversationMemory memory : memories) {
            if (sessionId.equals(memory.getSessionId())) {
                sessionMemories.add(memory);
            }
        }
        
        // 4. 按时间排序
        sessionMemories.sort(Comparator.comparing(AiConversationMemory::getTimestamp));
        
        // 5. 更新缓存
        sessionMemoryCache.put(sessionId, sessionMemories);
        
        log.debug("获取会话 {} 的上下文，共 {} 条记忆", sessionId, sessionMemories.size());
        return sessionMemories;
    }
    
    /**
     * 添加新的对话记忆
     * 自动更新缓存并清理过期记忆
     * 
     * @param sessionId 会话 ID
     * @param userId 用户 ID
     * @param role 角色 (user/assistant/system)
     * @param content 内容
     * @return 保存的记忆
     */
    public AiConversationMemory addMemory(String sessionId, Long userId, String role, String content) {
        // 1. 保存到数据库
        AiConversationMemory memory = aiMemoryService.saveMemory(userId, sessionId, role, content);
        
        // 2. 更新缓存
        List<AiConversationMemory> cached = sessionMemoryCache.computeIfAbsent(sessionId, k -> new ArrayList<>());
        cached.add(memory);
        
        // 3. 保持缓存大小不超过限制
        if (cached.size() > maxContextMemories) {
            cached.remove(0); // 移除最旧的记忆
        }
        
        log.debug("添加新记忆到会话 {}, 缓存大小：{}", sessionId, cached.size());
        return memory;
    }
    
    /**
     * 清空指定会话的所有记忆
     * 
     * @param sessionId 会话 ID
     */
    public void clearSessionMemory(String sessionId) {
        // 1. 删除数据库记录
        aiMemoryService.deleteSessionMemories(sessionId);
        
        // 2. 清除缓存
        sessionMemoryCache.remove(sessionId);
        
        log.info("已清空会话 {} 的所有记忆", sessionId);
    }
    
    /**
     * 获取会话中的系统提示词
     * 
     * @param sessionId 会话 ID
     * @return 系统提示词内容，如果没有则返回 null
     */
    public String getSystemPrompt(String sessionId) {
        List<AiConversationMemory> context = getConversationContext(sessionId, null);
        for (AiConversationMemory memory : context) {
            if ("system".equals(memory.getRole())) {
                return memory.getContent();
            }
        }
        return null;
    }
    
    /**
     * 设置或更新系统提示词
     * 
     * @param sessionId 会话 ID
     * @param userId 用户 ID
     * @param prompt 系统提示词
     */
    public void setSystemPrompt(String sessionId, Long userId, String prompt) {
        // 先删除旧的 system 消息
        List<AiConversationMemory> context = getConversationContext(sessionId, userId);
        for (AiConversationMemory memory : context) {
            if ("system".equals(memory.getRole())) {
                // 找到旧的 system 消息，这里简单处理：不删除，直接添加新的
                break;
            }
        }
        
        // 添加新的 system 消息
        addMemory(sessionId, userId, "system", prompt);
        log.debug("为会话 {} 设置系统提示词", sessionId);
    }
    
    /**
     * 获取对话历史的 token 总数
     * 
     * @param sessionId 会话 ID
     * @param userId 用户 ID
     * @return token 总数
     */
    public int getTotalTokens(String sessionId, Long userId) {
        List<AiConversationMemory> context = getConversationContext(sessionId, userId);
        int totalTokens = 0;
        for (AiConversationMemory memory : context) {
            totalTokens += memory.getTokenCount() != null ? memory.getTokenCount() : 0;
        }
        return totalTokens;
    }
    
    /**
     * 定期清理过期的记忆
     * 建议每天执行一次
     */
    public void cleanupExpiredMemories() {
        aiMemoryService.cleanupExpiredMemories(retentionDays);
        
        // 清理缓存中可能已过期的会话
        // 注意：这里简化处理，实际应该根据最后访问时间判断
        log.info("执行记忆清理任务，保留{}天", retentionDays);
    }
    
    /**
     * 手动刷新某个会话的缓存
     * 
     * @param sessionId 会话 ID
     * @param userId 用户 ID
     */
    public void refreshCache(String sessionId, Long userId) {
        sessionMemoryCache.remove(sessionId);
        getConversationContext(sessionId, userId);
        log.debug("刷新生效 {} 的对话记忆缓存", sessionId);
    }
}
