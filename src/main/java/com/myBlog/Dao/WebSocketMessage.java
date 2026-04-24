package com.myBlog.Dao;

import lombok.Data;

import java.io.Serializable;

@Data
public class WebSocketMessage implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /**
     * 消息类型
     * CHAT: 聊天消息
     * CONNECT: 连接消息
     * RECEIVED: 接收确认消息
     * ERROR: 错误消息
     * REGISTER_USER: 用户注册消息
     */
    private String type;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 会话ID
     */
    private String sessionId;
    
    /**
     * 用户 ID
     */
    private Long userId;
}