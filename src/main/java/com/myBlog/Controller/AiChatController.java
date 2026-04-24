package com.myBlog.Controller;

import com.myBlog.Dao.Messages;
import com.myBlog.Dao.WebSocketMessage;
import com.myBlog.Service.MessagesService;
import com.myBlog.Util.TokenUtil;
import com.myBlog.Vo.Result;
import com.myBlog.Handler.ChatWebSocketHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@Slf4j
public class AiChatController {
    
    @Autowired
    private MessagesService messagesService;
    
    @Autowired
    private ChatWebSocketHandler chatWebSocketHandler;
    
    /**
     * 获取聊天历史记录 (基于用户 ID)
     * @param userId 用户 ID
     * @return 聊天历史记录
     */
    @GetMapping("/history/{userId}")
    public Result<List<Messages>> getChatHistory(@PathVariable Long userId) {
        try {
            List<Messages> history = messagesService.getChatHistoryByUserId(userId);
            return Result.success(history);
        } catch (Exception e) {
            log.error("获取聊天历史记录失败，userId: {}", userId, e);
            return Result.fail("获取聊天历史记录失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据用户ID获取聊天历史记录 (备用接口)
     * @param userId 用户ID
     * @return 聊天历史记录
     */
    @GetMapping("/history/user/{userId}")
    public Result<List<Messages>> getChatHistoryByUserId(@PathVariable Long userId) {
        try {
            List<Messages> history = messagesService.getChatHistoryByUserId(userId);
            return Result.success(history);
        } catch (Exception e) {
            log.error("根据用户ID获取聊天历史记录失败, userId: {}", userId, e);
            return Result.fail("获取聊天历史记录失败: " + e.getMessage());
        }
    }
    
    /**
     * 手动发送消息（用于测试或特殊场景）
     * @param request 消息请求
     * @return 发送结果
     */
    @PostMapping("/send")
    public Result<String> sendMessage(@RequestBody Map<String, Object> request) {
        try {
            String content = (String) request.get("content");
            String sessionId = (String) request.get("sessionId");
            Long userId = (Long) request.get("userId");
            if (content == null || sessionId == null || userId == null) {
                return Result.fail("参数错误");
            }
            // 构造消息对象
            WebSocketMessage webSocketMessage = new WebSocketMessage();
            webSocketMessage.setType("CHAT");
            webSocketMessage.setContent(content);
            webSocketMessage.setSessionId(sessionId);
            webSocketMessage.setUserId(userId);
            // 直接处理消息
            chatWebSocketHandler.handleWebSocketMessage(webSocketMessage);
            return Result.success("请求响应成功");
        } catch (Exception e) {
            log.error("发送消息失败", e);
            return Result.fail("发送消息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取在线用户列表
     * @return 在线用户列表
     */
    @GetMapping("/online-users")
    public Result<Map<String, Object>> getOnlineUsers() {
        try {
            Map<String, Object> onlineUsers = chatWebSocketHandler.getOnlineUsers();
            return Result.success(onlineUsers);
        } catch (Exception e) {
            log.error("获取在线用户列表失败", e);
            return Result.fail("获取在线用户列表失败: " + e.getMessage());
        }
    }
}