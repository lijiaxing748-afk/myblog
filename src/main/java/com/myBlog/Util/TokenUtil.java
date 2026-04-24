package com.myBlog.Util;

import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@Component
public class TokenUtil {
    @Value("${jwt.secret}")
    private String secretKey;
    
    private static String SECRET_KEY;
    
    @PostConstruct
    public void init() {
        SECRET_KEY = secretKey;
    }
    
    public static String generateToken(String userId,String username){
        Map<String,Object> payload = new HashMap<>();
        payload.put("userId",userId);
        payload.put("username",username);
        payload.put("exp",System.currentTimeMillis()+1000*60*60*24*7);
        return JWTUtil.createToken(payload,SECRET_KEY.getBytes());
    }
    
    /**
     * 验证JWT token的有效性
     * @param token JWT token
     * @return token是否有效
     */
    public static boolean validateToken(String token){
      try {
          // 统一处理Bearer前缀
          if (token != null && token.startsWith("Bearer ")) {
              token = token.substring(7);
          }
          JWT jwt = JWTUtil.parseToken(token);
          return JWTUtil.verify(token, SECRET_KEY.getBytes());
      } catch (Exception e){
          e.printStackTrace(); // 打印异常信息以便调试
          return false;
      }
    }
    
    /**
     * 解析JWT token中的载荷信息
     * @param token JWT token
     * @return 载荷信息Map
     */
    public static Map<String,Object> parseToken(String token){
        // 处理Bearer前缀
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        if(validateToken(token)){
            JWT jwt = JWTUtil.parseToken(token);
            return jwt.getPayloads();
        }
        return null;
    }
    
    /**
     * 清理token的Bearer前缀
     * @param token 原始token
     * @return 清理后的token
     */
    public static String removeBearerPrefix(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return token;
    }
}