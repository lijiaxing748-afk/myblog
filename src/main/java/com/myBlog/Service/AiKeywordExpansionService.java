package com.myBlog.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * AI关键词扩展服务
 * 使用通义千问Qwen模型扩展用户搜索关键词，获取更多相关内容
 */
@Service
@Slf4j
public class AiKeywordExpansionService {

    @Value("${dashscope.api-key}")
    private String apiKey;

    @Value("${dashscope.url}")
    private String apiUrl;

    @Value("${dashscope.model:qwen-max}")
    private String model;

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public AiKeywordExpansionService() {
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 扩展关键词
     * @param originalKeyword 原始关键词
     * @return 扩展后的关键词列表（包含原始关键词）
     */
    public List<String> expandKeywords(String originalKeyword) {
        if (originalKeyword == null || originalKeyword.trim().isEmpty()) {
            return Arrays.asList(originalKeyword);
        }

        try {
            log.info("开始扩展关键词: {}", originalKeyword);

            String prompt = String.format(
                "请为关键词'%s'生成1个最相关的搜索关键词，要求：\n" +
                "1. 与原始关键词高度相关\n" +
                "2. 不超过10个字\n" +
                "3. 只返回关键词，不要有其他文字\n" +
                "\n" +
                "示例：\n" +
                "输入：人工智能\n" +
                "输出：AI技术",
                originalKeyword
            );

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", prompt);
            messages.add(userMessage);
            requestBody.put("messages", messages);
            
            String jsonBody = objectMapper.writeValueAsString(requestBody);

            // 发送HTTP请求
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .timeout(Duration.ofSeconds(15))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() != 200) {
                log.error("DashScope API 调用失败: status={}, body={}", response.statusCode(), response.body());
                return Arrays.asList(originalKeyword);
            }

            // 解析响应
            JsonNode rootNode = objectMapper.readTree(response.body());
            String content = rootNode.path("choices").get(0).path("message").path("content").asText();

            // 解析返回的关键词
            List<String> keywords = parseKeywords(content, originalKeyword);

            log.info("关键词扩展完成: 原始={}, 扩展后={}", originalKeyword, keywords);
            return keywords;

        } catch (Exception e) {
            log.error("关键词扩展失败，使用原始关键词: {}", originalKeyword, e);
            // 失败时返回原始关键词
            return Arrays.asList(originalKeyword);
        }
    }

    /**
     * 解析AI返回的关键词
     */
    private List<String> parseKeywords(String response, String originalKeyword) {
        List<String> keywords = new ArrayList<>();
        
        // 添加原始关键词
        keywords.add(originalKeyword);

        if (response == null || response.trim().isEmpty()) {
            return keywords;
        }

        // 按逗号或换行符分割
        String[] parts = response.split("[,，\\n]");
        for (String part : parts) {
            String keyword = part.trim();
            // 过滤空字符串和过长的关键词
            if (!keyword.isEmpty() && keyword.length() <= 20 && !keywords.contains(keyword)) {
                keywords.add(keyword);
            }
        }

        // 最多返回3个关键词（原始+2个扩展）
        return keywords.size() > 3 ? keywords.subList(0, 3) : keywords;
    }
}
