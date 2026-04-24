package com.myBlog.Config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myBlog.Handler.ChatWebSocketHandler;
import com.myBlog.Service.AiMemoryService;
import com.myBlog.Service.ConversationMemoryManager;
import com.myBlog.Service.MessagesService;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@TestConfiguration
@EnableWebSocket
public class TestWebSocketConfig implements WebSocketConfigurer {
    
    @MockBean
    private MessagesService messagesService;
    
    @MockBean
    private AiMemoryService aiMemoryService;
    
    @MockBean
    private ConversationMemoryManager memoryManager;
    
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
    
    @Bean
    @Primary
    public ChatWebSocketHandler chatWebSocketHandler(ObjectMapper objectMapper) {
        // 在测试环境中传入 null 作为依赖
        return new ChatWebSocketHandler(objectMapper, messagesService, aiMemoryService, memoryManager);
    }
    
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 注册 WebSocket 处理器，并允许跨域访问
        registry.addHandler(chatWebSocketHandler(objectMapper()), "/ws/chat")
                .setAllowedOrigins("*");
    }
}