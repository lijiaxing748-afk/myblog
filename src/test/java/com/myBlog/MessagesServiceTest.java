package com.myBlog;

import com.myBlog.Dao.Messages;
import com.myBlog.Service.MessagesService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional // 添加事务注解，测试完成后回滚数据
public class MessagesServiceTest {

    @Autowired
    private MessagesService messagesService;

    @Test
    public void testSaveMessage() {
        Messages message = new Messages();
        message.setRole("user");
        message.setSessionId("test-session");
        message.setContent("测试消息");
        message.setUserId(1L); // 使用有效的用户ID而不是null
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());

        // 保存消息
        boolean saved = messagesService.save(message);
        assertTrue(saved);
        assertNotNull(message.getId());
    }

    @Test
    public void testGetChatHistoryBySessionId() {
        // 确保使用唯一的会话ID避免与其他测试数据冲突
        String uniqueSessionId = "history-test-session-" + System.currentTimeMillis();
        
        // 先保存几条测试消息
        Messages message1 = new Messages();
        message1.setRole("user");
        message1.setSessionId(uniqueSessionId);
        message1.setContent("第一条测试消息");
        message1.setUserId(1L); // 使用有效的用户ID而不是null
        message1.setCreatedAt(LocalDateTime.now());
        message1.setUpdatedAt(LocalDateTime.now());
        messagesService.save(message1);

        Messages message2 = new Messages();
        message2.setRole("assistant");
        message2.setSessionId(uniqueSessionId);
        message2.setContent("第二条测试消息");
        message2.setUserId(1L); // 使用有效的用户ID而不是null
        message2.setCreatedAt(LocalDateTime.now().plusSeconds(1));
        message2.setUpdatedAt(LocalDateTime.now().plusSeconds(1));
        messagesService.save(message2);

        // 查询聊天历史
        List<Messages> history = messagesService.getChatHistoryBySessionId(uniqueSessionId);
        
        // 验证结果
        assertNotNull(history);
        assertEquals(2, history.size());
        assertEquals("第一条测试消息", history.get(0).getContent());
        assertEquals("第二条测试消息", history.get(1).getContent());
    }

    @Test
    public void testGetChatHistoryByUserId() {
        // 确保使用唯一的会话ID避免与其他测试数据冲突
        String uniqueSessionId1 = "user-history-test-1-" + System.currentTimeMillis();
        String uniqueSessionId2 = "user-history-test-2-" + System.currentTimeMillis();
        
        // 先保存几条测试消息
        Messages message1 = new Messages();
        message1.setRole("user");
        message1.setSessionId(uniqueSessionId1);
        message1.setContent("用户1的消息1");
        message1.setUserId(1L); // 使用有效的用户ID而不是null
        message1.setCreatedAt(LocalDateTime.now());
        message1.setUpdatedAt(LocalDateTime.now());
        messagesService.save(message1);

        Messages message2 = new Messages();
        message2.setRole("user");
        message2.setSessionId(uniqueSessionId2);
        message2.setContent("用户1的消息2");
        message2.setUserId(1L); // 使用有效的用户ID而不是null
        message2.setCreatedAt(LocalDateTime.now().plusSeconds(1));
        message2.setUpdatedAt(LocalDateTime.now().plusSeconds(1));
        messagesService.save(message2);

        // 查询用户聊天历史
        List<Messages> history = messagesService.getChatHistoryByUserId(1L);

        // 验证结果
        assertNotNull(history);
    }
    
    @Test
    public void testDeleteBySessionId() {
        // 确保使用唯一的会话ID避免与其他测试数据冲突
        String uniqueSessionId = "delete-test-session-" + System.currentTimeMillis();
        
        // 先保存几条测试消息
        Messages message1 = new Messages();
        message1.setRole("user");
        message1.setSessionId(uniqueSessionId);
        message1.setContent("测试删除的消息1");
        message1.setUserId(1L); // 使用有效的用户ID而不是null
        message1.setCreatedAt(LocalDateTime.now());
        message1.setUpdatedAt(LocalDateTime.now());
        messagesService.save(message1);

        Messages message2 = new Messages();
        message2.setRole("user");
        message2.setSessionId(uniqueSessionId);
        message2.setContent("测试删除的消息2");
        message2.setUserId(1L); // 使用有效的用户ID而不是null
        message2.setCreatedAt(LocalDateTime.now().plusSeconds(1));
        message2.setUpdatedAt(LocalDateTime.now().plusSeconds(1));
        messagesService.save(message2);
        
        // 删除消息
        boolean deleted = messagesService.deleteBySessionId(uniqueSessionId);
        assertTrue(deleted);
        
        // 验证消息已被删除
        List<Messages> history = messagesService.getChatHistoryBySessionId(uniqueSessionId);
        assertEquals(0, history.size());
    }
}
