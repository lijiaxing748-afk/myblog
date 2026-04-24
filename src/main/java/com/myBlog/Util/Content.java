package com.myBlog.Util;

import java.io.File;

public class Content {
    // 移除静态路径定义，改为在使用时动态获取
    public static final String USER_LOGIN_KEY = "User:login";
    public static final String USER_LOGIN_CODE_KEY = "User:login:code:";
    public static final String AVATAR_URL_PREFIX = "/avatar/";
    // RabbitMQ 相关常量已移除
    // public static final String AI_CHAT_QUEUE = "ai.chat.queue";
    // public static final String AI_CHAT_EXCHANGE = "ai.chat.exchange";
    // public static final String AI_CHAT_ROUTING_KEY = "ai.chat.routing.key";
    // post 缓存
    public static final String POST_CACHE_KEY = "post:";
    public static final String POST_List_CACHE_KEY = "post:list";
}