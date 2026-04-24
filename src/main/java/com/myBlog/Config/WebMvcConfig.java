package com.myBlog.Config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.io.File;

/**
 * Web MVC配置类
 * 用于配置Spring MVC的相关设置，包括JWT拦截器和跨域配置
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    
    @Autowired
    private JwtInterceptor jwtInterceptor;
    
    /**
     * 添加拦截器配置
     * 注册JWT拦截器，对API请求进行身份验证
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册JWT拦截器，对API请求进行身份验证
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/user/login")
                .excludePathPatterns("/api/user/register")
                .excludePathPatterns("/api/user/code")
                .excludePathPatterns("/api/messages/**") // 暂时排除消息接口，后续添加WebSocket支持
                .excludePathPatterns("/api/news/**") // 新闻接口公开访问
                .excludePathPatterns("/api/news/crawler/**"); // 爬虫接口
    }

    /**
     * 添加跨域映射配置
     * 允许前端跨域访问后端API接口
     * @param registry CORS注册器
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 解决跨域问题
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry  registry){
        String projectDir = System.getProperty("user.dir");
        
        // 配置头像访问路径
        String avatarPath = projectDir + File.separator + "uploads" + File.separator + "avatar" + File.separator;
        registry.addResourceHandler("/avatar/**")
                .addResourceLocations("file:" + avatarPath);
        
        // 配置封面图片访问路径
        String coversPath = projectDir + File.separator + "uploads" + File.separator + "covers" + File.separator;
        registry.addResourceHandler("/uploads/covers/**")
                .addResourceLocations("file:" + coversPath);
        
        // 配置普通图片访问路径
        String imagesPath = projectDir + File.separator + "uploads" + File.separator + "images" + File.separator;
        registry.addResourceHandler("/uploads/images/**")
                .addResourceLocations("file:" + imagesPath);
    }
}