package com.myBlog.Config;

import com.myBlog.Util.TokenUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取请求头中的token
        String token = request.getHeader("Authorization");
        // 如果没有token，放行OPTIONS请求（解决跨域问题）
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }
        // 如果没有token，返回401
        if (token == null || token.isEmpty()) {
            response.setStatus(401);
            return false;
        }
        // 验证token（TokenUtil内部会处理Bearer前缀）
        if (!TokenUtil.validateToken(token)) {
            response.setStatus(401);
            return false;
        }
        // 解析token中的用户信息
        Map<String, Object> claims = TokenUtil.parseToken(token);
        // 将userId设置为Integer类型
        Object userId = claims.get("userId");
        if (userId instanceof String) {
            request.setAttribute("userId", Integer.valueOf((String) userId));
        } else {
            request.setAttribute("userId", userId);
        }
        request.setAttribute("username", claims.get("username"));

        return true;
    }
}