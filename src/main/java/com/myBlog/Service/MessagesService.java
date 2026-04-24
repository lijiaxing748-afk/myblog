package com.myBlog.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.myBlog.Dao.Messages;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MessagesService extends IService<Messages> {
    /**
     * 根据会话ID获取聊天历史
     * @param sessionId 会话ID
     * @return 聊天历史记录
     */
    List<Messages> getChatHistoryBySessionId(String sessionId);
    
    /**
     * 根据用户 ID 获取聊天历史
     * @param userId 用户 ID
     * @return 聊天历史记录
     */
    List<Messages> getChatHistoryByUserId(Long userId);
        
    /**
     * 根据用户 ID 获取最近的 N 条聊天记录
     * @param userId 用户 ID
     * @param limit 限制条数
     * @return 最近的聊天记录
     */
    List<Messages> getRecentMessagesByUserId(Long userId, int limit);
    
    /**
     * 根据会话ID删除聊天记录
     * @param sessionId 会话ID
     * @return 是否删除成功
     */
    boolean deleteBySessionId(String sessionId);
}