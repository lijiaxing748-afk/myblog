package com.myBlog.Handler;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.myBlog.Dao.Messages;
import com.myBlog.Dao.WebSocketMessage;
import com.myBlog.Service.AiMemoryService;
import com.myBlog.Service.ConversationMemoryManager;
import com.myBlog.Service.MessagesService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class ChatWebSocketHandler extends TextWebSocketHandler {
    // 存储 WebSocket 会话
    private final ConcurrentHashMap<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    // 存储用户与会话的映射关系
    private final ConcurrentHashMap<Long, String> userSessionMap = new ConcurrentHashMap<>();
    // 用于同步发送消息的锁
    private final ConcurrentHashMap<String, Object> sessionLocks = new ConcurrentHashMap<>();
    // 用于限制同一用户的请求频率（防止短时间重复请求）
    private final ConcurrentHashMap<Long, Long> lastRequestTime = new ConcurrentHashMap<>();
    // 最小请求间隔时间（毫秒）
    private static final long MIN_REQUEST_INTERVAL_MS = 2000;
    // AI 请求超时时间（秒）
    private static final int AI_REQUEST_TIMEOUT_SECONDS = 60;
    // 最大重试次数
    private static final int MAX_RETRY_COUNT = 3;
    // 重试间隔时间（毫秒）
    private static final long RETRY_DELAY_MS = 1000;
    private final ObjectMapper objectMapper;
    private final MessagesService messagesService;
    private final AiMemoryService aiMemoryService;
    private final ConversationMemoryManager memoryManager;
    
    // DeepSeek 配置（保留，可切换回来）
    @Value("${deepseek.api-key}")
    private String deepseekApiKey;

    @Value("${deepseek.url}")
    private String deepseekApiUrl;

    @Value("${deepseek.model}")
    private String deepseekModel;

    // DashScope 通义千问配置（支持联网搜索）
    @Value("${dashscope.api-key}")
    private String apiKey;

    @Value("${dashscope.url}")
    private String apiUrl;

    @Value("${dashscope.model}")
    private String model;

    @Value("${dashscope.enable-search:true}")
    private boolean enableSearch;
    
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .version(HttpClient.Version.HTTP_1_1)  // 使用 HTTP/1.1 避免 HTTP/2 并发限制
            .build();
    
    public ChatWebSocketHandler(ObjectMapper objectMapper, MessagesService messagesService, 
                                AiMemoryService aiMemoryService, ConversationMemoryManager memoryManager) {
        this.objectMapper = objectMapper;
        this.messagesService = messagesService;
        this.aiMemoryService = aiMemoryService;
        this.memoryManager = memoryManager;
    }
    
    /**
     * 连接建立后触发
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 将会话存储到 map 中
        sessions.put(session.getId(), session);
        log.info("WebSocket 连接已建立：{}", session.getId());
        // 发送连接成功的消息给客户端
        WebSocketMessage connectMsg = new WebSocketMessage();
        connectMsg.setType("CONNECT");
        connectMsg.setContent("连接成功");
        connectMsg.setSessionId(session.getId());
        sendMessage(session, connectMsg);
    }
    
    /**
     * 接收客户端消息时触发
     */
    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage textMessage) throws Exception {
        try {
            // 解析客户端发送的消息
            WebSocketMessage webSocketMessage = objectMapper.readValue(textMessage.getPayload(), WebSocketMessage.class);
            webSocketMessage.setSessionId(session.getId());
            // 根据消息类型处理
            switch (webSocketMessage.getType()) {
                case "CHAT":
                    log.info("收到消息：{}", webSocketMessage.getContent());
                    handleChatMessage(session, webSocketMessage);
                    break;
                case "REGISTER_USER":
                    handleUserRegistration(session, webSocketMessage);
                    break;
                default:
                    log.warn("未知的消息类型：{}", webSocketMessage.getType());
                    sendErrorMessage(session, "未知的消息类型");
            }
        } catch (Exception e) {
            log.error("处理 WebSocket 消息异常", e);
            sendErrorMessage(session, "消息处理失败：" + e.getMessage());
        }
    }
    
    /**
     * 处理聊天消息
     */
    private void handleChatMessage(WebSocketSession session, WebSocketMessage webSocketMessage) throws Exception {
        Long userId = webSocketMessage.getUserId();
        
        // 检查请求频率
        Long lastTime = lastRequestTime.get(userId);
        if (lastTime != null) {
            long now = System.currentTimeMillis();
            if (now - lastTime < MIN_REQUEST_INTERVAL_MS) {
                log.warn("请求过于频繁，已忽略。userId: {}, 距离上次请求：{}ms", userId, (now - lastTime));
                return;
            }
        }
        lastRequestTime.put(userId, System.currentTimeMillis());
        
        // 如果是错误消息，直接忽略，不处理
        if (webSocketMessage.getContent().startsWith("错误:")) {
            log.warn("收到错误消息，已忽略：{}", webSocketMessage.getContent());
            return;
        }
        // 发送接收确认消息
        WebSocketMessage ackMsg = new WebSocketMessage();
        ackMsg.setType("RECEIVED");
        ackMsg.setContent("消息已接收，AI 正在思考...");
        ackMsg.setSessionId(webSocketMessage.getSessionId());
        ackMsg.setUserId(userId);
        sendMessage(session, ackMsg);
            
        Messages message = new Messages();
        message.setRole("user");
        message.setSessionId(webSocketMessage.getSessionId());
        String content = webSocketMessage.getContent();
        if (content == null || content.trim().isEmpty()) {
            log.warn("收到空消息，已忽略。sessionId: {}", webSocketMessage.getSessionId());
            sendErrorMessage(session, "消息内容不能为空");
            return;
        }
        message.setContent(content);
        message.setUserId(userId);
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());
        
        log.debug("准备保存消息 - role: {}, sessionId: {}, content length: {}, userId: {}", 
            message.getRole(), message.getSessionId(), message.getContent().length(), message.getUserId());
            
        // 保存用户消息到数据库
        messagesService.save(message);
            
        // 保存到 AI 记忆系统 (使用记忆管理器)
        memoryManager.addMemory(
            webSocketMessage.getSessionId(),
            webSocketMessage.getUserId(),
            "user",
            webSocketMessage.getContent()
        );
            
        // 直接调用 AI 服务获取回复（异步处理）
        Thread aiThread = new Thread(() -> {
            try {
                callAiAndReply(session, webSocketMessage, message);
            } catch (Exception e) {
                log.error("异步调用 AI 服务失败", e);
                // 异步线程中的异常需要单独处理，避免线程静默失败
                try {
                    sendErrorToUser(session, webSocketMessage, "AI 服务异常：" + e.getMessage());
                } catch (Exception ex) {
                    log.error("发送错误消息失败", ex);
                }
            }
        });
        aiThread.setDaemon(true);  // 设置为守护线程，避免阻止 JVM 关闭
        aiThread.start();
    }
        
    /**
     * 调用 AI 服务并发送回复 (使用 HTTP Client 直接调用 DeepSeek API)
     * 添加了超时控制和重试机制
     */
    private void callAiAndReply(WebSocketSession session, WebSocketMessage webSocketMessage, Messages userMessage) throws Exception {
        int retryCount = 0;
        Exception lastException = null;
        
        // 重试机制：最多重试 MAX_RETRY_COUNT 次
        while (retryCount < MAX_RETRY_COUNT) {
            try {
                // 获取对话上下文 (使用记忆管理器，自动管理缓存和记忆数量)
                List<com.myBlog.Dao.AiConversationMemory> context = 
                    memoryManager.getConversationContext(userMessage.getSessionId(), userMessage.getUserId());
                
                // 构建消息列表
                List<Object> messages = new ArrayList<>();
                
                // 获取当前系统时间，告诉 AI 现在的时间
                java.time.LocalDateTime now = java.time.LocalDateTime.now();
                java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy 年 MM 月 dd 日 HH 时 mm 分 ss 秒 EEEE", java.util.Locale.CHINA);
                String currentTime = now.format(formatter);
                
                // 添加系统角色 (AI 人设)
                String aiPersona = "禁止发送 emoji 表情，可以发送颜文字，你是一个专业的技术博客助手兼职猫娘，你的名字叫云朵 bot。你需要保持友好、专业和耐心的态度。你的回答应该清晰、准确，并尽可能提供示例代码或具体步骤。如果遇到你不确定的问题，请诚实说明，并建议用户寻求其他资源。对用户说话语气温柔充满诱惑力和吸引力，像一个小猫娘一样可可爱爱。\n\n【重要】你的所有回答都必须使用 Markdown 格式：\n- 代码块使用 ```language 代码 ``` 格式\n- 标题使用 # ## ### 等级\n- 列表使用 - 或 1. 格式\n- 重点内容使用 **加粗** 或 *斜体*\n- 行内代码使用 `反引号` 包裹\n\n【当前时间信息】\n现在是：" + currentTime + "\n\n当用户询问时间、日期相关问题时，请以上述时间为准进行回答。\n\n【联网搜索能力】\n你已启用联网搜索功能（通过通义千问 DashScope API），可以实时获取互联网上的最新信息。当用户询问需要实时信息的问题（如最新新闻、天气、股票、体育赛事、技术动态等），可以自动联网搜索获取最新数据。请根据搜索结果给出准确的回答，并注明信息来源。如果搜索结果中没有相关信息，请如实告知用户。";
                messages.add(Map.of("role", "system", "content", aiPersona));
                
                // 添加历史对话作为上下文（只添加最近的用户消息，避免 AI 陷入自我循环）
                // 最多保留 5 条用户消息作为上下文，且过滤掉错误消息
                int userMessageCount = 0;
                for (int i = context.size() - 1; i >= 0 && userMessageCount < 5; i--) {
                    com.myBlog.Dao.AiConversationMemory memory = context.get(i);
                    // 过滤掉错误消息，避免错误信息污染上下文
                    if ("user".equals(memory.getRole()) && !memory.getContent().startsWith("错误:")) {
                        messages.add(0, Map.of("role", memory.getRole(), "content", memory.getContent()));
                        userMessageCount++;
                    }
                }
                
                // 添加当前用户消息
                messages.add(Map.of("role", "user", "content", webSocketMessage.getContent()));
                
                // 构建请求体
                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("model", model);
                requestBody.put("messages", messages);

                // 启用通义千问的联网搜索功能（DashScope API 原生支持）
                if (enableSearch) {
                    requestBody.put("enable_search", true);
                }
                
                String jsonBody = objectMapper.writeValueAsString(requestBody);
                log.debug("发送给 AI 的请求：{}", jsonBody);
                
                // 创建 HTTP 请求
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(apiUrl))
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + apiKey)
                        .timeout(Duration.ofSeconds(AI_REQUEST_TIMEOUT_SECONDS))
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .build();
                
                // 发送请求并获取响应
                log.debug("正在调用 AI API，超时时间：{}秒，重试次数：{}/{}", AI_REQUEST_TIMEOUT_SECONDS, retryCount + 1, MAX_RETRY_COUNT);
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                
                log.debug("AI API 响应状态码：{}, 响应内容：{}", response.statusCode(), response.body());
                
                if (response.statusCode() == 200) {
                    // 解析响应
                    JsonNode jsonResponse = objectMapper.readTree(response.body());
                    JsonNode choices = jsonResponse.get("choices");
                    
                    if (choices != null && choices.isArray() && choices.size() > 0) {
                        JsonNode firstChoice = choices.get(0);
                        JsonNode messageNode = firstChoice.get("message");
                        if (messageNode != null) {
                            JsonNode content = messageNode.get("content");
                            if (content != null) {
                                String aiResponse = content.asText();
                                log.debug("AI 回复：{}", aiResponse);
                                
                                // 保存 AI 回复到数据库
                                Messages aiMessage = new Messages();
                                aiMessage.setRole("assistant");
                                aiMessage.setSessionId(userMessage.getSessionId());
                                aiMessage.setContent(aiResponse);
                                aiMessage.setUserId(userMessage.getUserId());
                                aiMessage.setCreatedAt(LocalDateTime.now());
                                aiMessage.setUpdatedAt(LocalDateTime.now());
                                messagesService.save(aiMessage);
                                
                                // 保存到 AI 记忆系统 (使用记忆管理器)
                                memoryManager.addMemory(
                                    userMessage.getSessionId(),
                                    userMessage.getUserId(),
                                    "assistant",
                                    aiResponse
                                );
                                
                                // 构造 websocket 消息
                                WebSocketMessage aiMsg = new WebSocketMessage();
                                aiMsg.setType("CHAT");
                                aiMsg.setContent(aiResponse);
                                aiMsg.setSessionId(userMessage.getSessionId());
                                aiMsg.setUserId(userMessage.getUserId());
                                
                                // 通过 Websocket 发送给指定用户
                                sendMessageToUser(userMessage.getUserId(), aiMsg);
                                log.info("AI 回复已发送给用户 {}", userMessage.getUserId());
                                
                                // 成功处理，退出重试循环
                                return;
                            }
                        }
                    } else {
                        log.error("AI API 返回格式异常：{}", response.body());
                        sendErrorToUser(session, webSocketMessage, "AI 回复格式异常");
                        return;
                    }
                } else {
                    log.error("AI API 调用失败，状态码：{}，响应：{}", response.statusCode(), response.body());
                    sendErrorToUser(session, webSocketMessage, "AI 服务调用失败：" + response.statusCode());
                    return;
                }
                
            } catch (java.net.http.HttpTimeoutException e) {
                retryCount++;
                lastException = e;
                log.warn("AI API 请求超时，第 {} 次重试，将等待 {}ms 后重试", retryCount, RETRY_DELAY_MS, e);
                
                if (retryCount >= MAX_RETRY_COUNT) {
                    log.error("AI API 请求超时，已达到最大重试次数 {}", MAX_RETRY_COUNT, e);
                    sendErrorToUser(session, webSocketMessage, "AI 服务响应超时，请稍后重试");
                    throw e;
                }
                
                // 等待一段时间后重试
                try {
                    Thread.sleep(RETRY_DELAY_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    log.error("重试等待被中断", ie);
                    sendErrorToUser(session, webSocketMessage, "AI 服务被中断");
                    throw ie;
                }
            } catch (Exception e) {
                log.error("调用 AI 服务异常", e);
                sendErrorToUser(session, webSocketMessage, "AI 服务异常：" + e.getMessage());
                throw e;
            }
        }
        
        // 如果达到最大重试次数仍然失败
        if (retryCount >= MAX_RETRY_COUNT && lastException != null) {
            log.error("AI API 调用失败，已达到最大重试次数", lastException);
            sendErrorToUser(session, webSocketMessage, "AI 服务暂时不可用，请稍后重试");
            throw lastException;
        }
    }
        
    /**
     * 发送错误消息给用户
     */
    private void sendErrorToUser(WebSocketSession session, WebSocketMessage webSocketMessage, String errorMsg) throws Exception {
        WebSocketMessage errorResponse = new WebSocketMessage();
        errorResponse.setType("ERROR");
        errorResponse.setContent(errorMsg);
        errorResponse.setSessionId(webSocketMessage.getSessionId());
        errorResponse.setUserId(webSocketMessage.getUserId());
        sendMessageToUser(webSocketMessage.getUserId(), errorResponse);
    }

    
    /**
     * 处理用户注册（将用户 ID 与会话关联）
     */
    private void handleUserRegistration(WebSocketSession session, WebSocketMessage webSocketMessage) {
        Long userId = webSocketMessage.getUserId();
        if (userId != null) {
            userSessionMap.put(userId, session.getId());
            log.info("用户 {} 已注册到会话 {}", userId, session.getId());
        }
    }
    
    /**
     * 连接关闭后触发
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String sessionId = session.getId();
        sessions.remove(sessionId);
        sessionLocks.remove(sessionId);  // 清理锁
        
        // 从用户会话映射中移除，同时清理请求时间记录
        for (Map.Entry<Long, String> entry : userSessionMap.entrySet()) {
            if (entry.getValue().equals(sessionId)) {
                Long userId = entry.getKey();
                userSessionMap.remove(userId);
                lastRequestTime.remove(userId);  // 清理请求时间记录
                break;
            }
        }
        log.info("WebSocket 连接已关闭：{} 状态：{}", sessionId, status);
    }
    
    /**
     * 向指定会话发送消息（线程安全）
     */
    public void sendMessage(WebSocketSession session, WebSocketMessage message) throws Exception {
        if (session.isOpen()) {
            String sessionId = session.getId();
            Object lock = sessionLocks.computeIfAbsent(sessionId, k -> new Object());
            
            synchronized (lock) {
                try {
                    String payload = objectMapper.writeValueAsString(message);
                    session.sendMessage(new TextMessage(payload));
                } finally {
                    // 清理不再使用的锁（避免内存泄漏）
                    if (sessions.containsKey(sessionId)) {
                        sessionLocks.remove(sessionId);
                    }
                }
            }
        }
    }
    
    /**
     * 向指定用户发送消息
     */
    public void sendMessageToUser(Long userId, WebSocketMessage message) throws Exception {
        String sessionId = userSessionMap.get(userId);
        if (sessionId != null) {
            WebSocketSession session = sessions.get(sessionId);
            if (session != null && session.isOpen()) {
                sendMessage(session, message);
            }
        }
    }

    /**
     * 发送错误消息
     */
    public void sendErrorMessage(WebSocketSession session, String errorMessage) throws Exception {
        WebSocketMessage errorMsg = new WebSocketMessage();
        errorMsg.setType("ERROR");
        errorMsg.setContent(errorMessage);
        sendMessage(session, errorMsg);
    }
    
    /**
     * 获取会话
     */
    public WebSocketSession getSession(String sessionId) {
        return sessions.get(sessionId);
    }
    
    /**
     * 获取在线用户信息
     */
    public java.util.Map<String, Object> getOnlineUsers() {
        java.util.Map<String, Object> onlineInfo = new java.util.HashMap<>();
        onlineInfo.put("totalSessions", sessions.size());
        onlineInfo.put("userSessions", userSessionMap.size());
        onlineInfo.put("sessions", sessions.keySet());
        return onlineInfo;
    }
    
    /**
     * 用于 Controller 中直接处理消息的方法
     */
    public void handleWebSocketMessage(WebSocketMessage webSocketMessage) throws Exception {
        WebSocketSession session = sessions.get(webSocketMessage.getSessionId());
        if (session != null) {
            handleChatMessage(session, webSocketMessage);
        }
    }
    
    // 为测试添加的 getter 方法
    public ConcurrentHashMap<String, WebSocketSession> getSessions() {
        return sessions;
    }
    
    public ConcurrentHashMap<Long, String> getUserSessionMap() {
        return userSessionMap;
    }
}
