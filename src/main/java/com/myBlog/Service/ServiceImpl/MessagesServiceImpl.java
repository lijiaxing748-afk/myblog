package com.myBlog.Service.ServiceImpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.myBlog.Dao.Messages;
import com.myBlog.Mapper.MessagesMapper;
import com.myBlog.Service.MessagesService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class MessagesServiceImpl extends ServiceImpl<MessagesMapper, Messages> implements MessagesService {
    
    @Override
    public List<Messages> getChatHistoryBySessionId(String sessionId) {
        return lambdaQuery()
                .eq(Messages::getSessionId, sessionId)
                .orderByAsc(Messages::getCreatedAt)
                .list();
    }
    
    @Override
    public List<Messages> getChatHistoryByUserId(Long userId) {
        return lambdaQuery()
                .eq(Messages::getUserId, userId)
                .orderByDesc(Messages::getCreatedAt)
                .last("LIMIT 50")
                .list();
    }
    
    @Override
    public List<Messages> getRecentMessagesByUserId(Long userId, int limit) {
        return lambdaQuery()
                .eq(Messages::getUserId, userId)
                .orderByDesc(Messages::getCreatedAt)
                .last("LIMIT " + limit)
                .list();
    }
    
    @Override
    public boolean deleteBySessionId(String sessionId) {
        return lambdaUpdate()
                .eq(Messages::getSessionId, sessionId)
                .remove();
    }
}
