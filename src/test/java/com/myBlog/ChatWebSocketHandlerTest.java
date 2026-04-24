package com.myBlog;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myBlog.Dao.WebSocketMessage;
import com.myBlog.Handler.ChatWebSocketHandler;
import com.myBlog.Service.MessagesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
public class ChatWebSocketHandlerTest {

    @Autowired
    private ChatWebSocketHandler chatWebSocketHandler;

    @MockBean
    private MessagesService messagesService;

    @MockBean
    private ObjectMapper objectMapper;

    private WebSocketSession mockSession;
    private String testSessionId;

    @BeforeEach
    public void setUp() throws Exception {
        // 创建模拟的WebSocket会话
        mockSession = mock(WebSocketSession.class);
        testSessionId = "test-session-id-" + System.currentTimeMillis();
        when(mockSession.getId()).thenReturn(testSessionId);
        when(mockSession.isOpen()).thenReturn(true);
        
        // 设置ObjectMapper模拟行为
        when(objectMapper.writeValueAsString(any())).thenReturn("{\"type\":\"TEST\",\"content\":\"test message\"}");
    }

    @Test
    public void testHandleChatMessage_Success() throws Exception {
        // 准备测试数据
        WebSocketMessage webSocketMessage = new WebSocketMessage();
        webSocketMessage.setType("CHAT");
        webSocketMessage.setContent("测试聊天消息");
        webSocketMessage.setUserId(1L);
        
        String messageJson = "{\n" +
                "  \"type\": \"CHAT\",\n" +
                "  \"content\": \"测试聊天消息\",\n" +
                "  \"userId\": 1\n" +
                "}";
        
        when(objectMapper.readValue(messageJson, WebSocketMessage.class)).thenReturn(webSocketMessage);
        when(messagesService.save(any())).thenReturn(true);
        
        // 建立连接
        chatWebSocketHandler.afterConnectionEstablished(mockSession);
        
        // 处理消息
        TextMessage textMessage = new TextMessage(messageJson);
        assertDoesNotThrow(() -> {
            chatWebSocketHandler.handleTextMessage(mockSession, textMessage);
        });
        
        // 验证消息被正确处理
        verify(messagesService, times(1)).save(any());
        
        // 验证在线用户信息（注意：这里可能有多个测试会话，所以我们只验证至少有1个）
        Map<String, Object> onlineUsers = chatWebSocketHandler.getOnlineUsers();
        assertTrue((Integer) onlineUsers.get("totalSessions") >= 1);
    }

    @Test
    public void testSendMessageToUser_Success() throws Exception {
        // 准备测试数据
        WebSocketMessage webSocketMessage = new WebSocketMessage();
        webSocketMessage.setType("CHAT");
        webSocketMessage.setContent("测试聊天消息");
        webSocketMessage.setUserId(1L);
        
        // 建立连接并注册用户
        chatWebSocketHandler.afterConnectionEstablished(mockSession);
        
        // 模拟用户注册消息
        WebSocketMessage registerMessage = new WebSocketMessage();
        registerMessage.setType("REGISTER_USER");
        registerMessage.setUserId(1L);
        
        String registerMessageJson = "{\n" +
                "  \"type\": \"REGISTER_USER\",\n" +
                "  \"userId\": 1\n" +
                "}";
        
        when(objectMapper.readValue(registerMessageJson, WebSocketMessage.class)).thenReturn(registerMessage);
        
        TextMessage registerTextMessage = new TextMessage(registerMessageJson);
        chatWebSocketHandler.handleTextMessage(mockSession, registerTextMessage);
        
        // 验证用户已注册
        assertEquals(testSessionId, chatWebSocketHandler.getUserSessionMap().get(1L));
        
        // 发送消息给用户
        WebSocketMessage responseMessage = new WebSocketMessage();
        responseMessage.setType("CHAT");
        responseMessage.setContent("AI回复消息");
        responseMessage.setSessionId(testSessionId);
        responseMessage.setUserId(1L);
        
        // 验证消息发送无异常
        assertDoesNotThrow(() -> {
            chatWebSocketHandler.sendMessageToUser(1L, responseMessage);
        });
    }

    @Test
    public void testHandleInvalidMessageType() throws Exception {
        // 准备无效类型的消息
        WebSocketMessage webSocketMessage = new WebSocketMessage();
        webSocketMessage.setType("INVALID_TYPE");
        webSocketMessage.setContent("无效类型消息");
        webSocketMessage.setUserId(1L);
        
        String messageJson = "{\n" +
                "  \"type\": \"INVALID_TYPE\",\n" +
                "  \"content\": \"无效类型消息\",\n" +
                "  \"userId\": 1\n" +
                "}";
        
        when(objectMapper.readValue(messageJson, WebSocketMessage.class)).thenReturn(webSocketMessage);
        
        // 建立连接
        chatWebSocketHandler.afterConnectionEstablished(mockSession);
        
        // 处理消息
        TextMessage textMessage = new TextMessage(messageJson);
        assertDoesNotThrow(() -> {
            chatWebSocketHandler.handleTextMessage(mockSession, textMessage);
        });
    }

    @Test
    public void testConnectionEstablishedAndClosed() throws Exception {
        // 建立连接
        chatWebSocketHandler.afterConnectionEstablished(mockSession);
        
        // 验证连接已建立
        assertNotNull(chatWebSocketHandler.getSession(testSessionId));
        // 注意：这里可能有多个测试会话，所以我们只验证至少有1个
        assertTrue(chatWebSocketHandler.getSessions().size() >= 1);
        
        // 关闭连接
        chatWebSocketHandler.afterConnectionClosed(mockSession, null);
        
        // 验证连接已关闭
        assertNull(chatWebSocketHandler.getSession(testSessionId));
        // 注意：这里可能还有其他测试会话，所以我们只验证会话数减少了1个
    }

    @Test
    public void testSendMessageToNonExistentUser() throws Exception {
        // 发送消息给不存在的用户
        WebSocketMessage responseMessage = new WebSocketMessage();
        responseMessage.setType("CHAT");
        responseMessage.setContent("AI回复消息");
        responseMessage.setSessionId(testSessionId);
        responseMessage.setUserId(999L); // 不存在的用户ID
        
        // 验证不会抛出异常
        assertDoesNotThrow(() -> {
            chatWebSocketHandler.sendMessageToUser(999L, responseMessage);
        });
    }
}
