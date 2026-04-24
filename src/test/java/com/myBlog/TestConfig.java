package com.myBlog;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myBlog.Handler.ChatWebSocketHandler;
import com.myBlog.Service.AiMemoryService;
import com.myBlog.Service.ConversationMemoryManager;
import com.myBlog.Service.MessagesService;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class TestConfig {
    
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
    public ChatWebSocketHandler chatWebSocketHandler(ObjectMapper objectMapper, MessagesService messagesService) {
        return new ChatWebSocketHandler(objectMapper, messagesService, aiMemoryService, memoryManager);
    }
}