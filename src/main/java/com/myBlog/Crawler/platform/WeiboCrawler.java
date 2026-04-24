package com.myBlog.Crawler.platform;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.myBlog.Crawler.AbstractNewsCrawler;
import com.myBlog.Dto.NewsArticleDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 微博热搜爬虫
 * API: https://weibo.com/ajax/side/hotSearch
 */
@Slf4j
@Component
public class WeiboCrawler extends AbstractNewsCrawler {

    @Override
    public String getPlatformName() {
        return "微博";
    }

    @Override
    protected String getApiUrl() {
        return "https://weibo.com/ajax/side/hotSearch";
    }

    @Override
    protected List<NewsArticleDTO> parseResponse(JSONObject responseJson) {
        List<NewsArticleDTO> articles = new ArrayList<>();

        JSONObject data = responseJson.getJSONObject("data");
        if (data == null) return articles;

        JSONArray realtime = data.getJSONArray("realtime");
        if (realtime == null) return articles;

        for (int i = 0; i < Math.min(realtime.size(), 30); i++) {
            JSONObject item = realtime.getJSONObject(i);
            if (item == null) continue;

            String word = item.getStr("word", "");
            if (word.isEmpty()) continue;

            NewsArticleDTO dto = new NewsArticleDTO();
            dto.setUniqueKey(generateUniqueKey("weibo", word));
            dto.setTitle(word);

            // 摘要：使用标签描述或话题描述
            String note = item.getStr("note", "");
            String labelName = item.getStr("label_name", "");
            dto.setSummary(note.isEmpty() ? (labelName.isEmpty() ? word : labelName) : note);

            // 链接
            dto.setContentUrl("https://s.weibo.com/weibo?q=%23" + word + "%23");

            // 封面图：微博热搜可能有icon
            String iconDesc = item.getStr("icon_desc", "");
            if ("热".equals(iconDesc) || "沸".equals(iconDesc) || "爆".equals(iconDesc)) {
                // 微博热搜没有直接图片，但可以标记
            }

            dto.setCategoryId(1); // 头条分类
            dto.setSourcePlatform("微博");
            dto.setAuthor("微博热搜");
            dto.setPublishTime(LocalDateTime.now());

            // 热度值
            Integer num = item.getInt("num", 0);
            dto.setHotValue(num);

            articles.add(dto);
        }

        return articles;
    }

    /**
     * 根据关键字搜索微博
     */
    @Override
    public List<NewsArticleDTO> searchByKeyword(String keyword, Integer maxResults) {
        List<NewsArticleDTO> articles = new ArrayList<>();
        
        if (maxResults == null || maxResults <= 0) {
            maxResults = 30;  // 增加默认值到30
        }
        
        try {
            // 微博移动端搜索API
            String encodedKeyword = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
            String url = String.format(
                "https://m.weibo.cn/api/container/getIndex?containerid=100103type%%3D60%%26q%%3D%s&page=1",
                encodedKeyword
            );
            
            log.info("[微博] 开始关键字搜索: keyword={}, maxResults={}", keyword, maxResults);
            
            String responseBody = HttpRequest.get(url)
                .header("User-Agent", "Mozilla/5.0 (iPhone; CPU iPhone OS 14_0 like Mac OS X) AppleWebKit/605.1.15")
                .header("Accept", "application/json, text/plain, */*")
                .header("Referer", "https://m.weibo.cn/")
                .header("X-Requested-With", "XMLHttpRequest")
                .timeout(10000)
                .execute()
                .body();
            
            if (responseBody == null || responseBody.isEmpty()) {
                log.warn("[微博] 搜索响应为空: keyword={}", keyword);
                return articles;
            }
            
            JSONObject json = new JSONObject(responseBody);
            
            // 检查返回状态
            if (json.getInt("ok", 0) != 1) {
                log.error("[微博] 搜索失败: ok={}", json.getInt("ok"));
                return articles;
            }
            
            JSONObject data = json.getJSONObject("data");
            if (data == null) {
                log.warn("[微博] 搜索结果为空: keyword={}", keyword);
                return articles;
            }
            
            JSONArray cards = data.getJSONArray("cards");
            if (cards == null || cards.isEmpty()) {
                log.info("[微博] 未找到相关结果: keyword={}", keyword);
                return articles;
            }
            
            // 解析搜索结果
            int count = 0;
            for (int i = 0; i < cards.size() && count < maxResults; i++) {
                JSONObject card = cards.getJSONObject(i);
                if (card == null) continue;
                
                // 获取卡片组
                JSONArray cardGroup = card.getJSONArray("card_group");
                if (cardGroup == null || cardGroup.isEmpty()) continue;
                
                for (int j = 0; j < cardGroup.size() && count < maxResults; j++) {
                    JSONObject item = cardGroup.getJSONObject(j);
                    if (item == null) continue;
                    
                    NewsArticleDTO dto = parseSearchResult(item);
                    if (dto != null) {
                        articles.add(dto);
                        count++;
                    }
                }
            }
            
            log.info("[微博] 关键字搜索完成: keyword={}, count={}", keyword, articles.size());
            
        } catch (Exception e) {
            log.error("[微博] 关键字搜索失败: keyword={}", keyword, e);
        }
        
        return articles;
    }
    
    /**
     * 解析微博搜索结果
     */
    private NewsArticleDTO parseSearchResult(JSONObject item) {
        try {
            // 获取mblog对象
            JSONObject mblog = item.getJSONObject("mblog");
            if (mblog == null) {
                return null;
            }
            
            String mid = mblog.getStr("mid", "");
            if (mid.isEmpty()) {
                return null;
            }
            
            // 文本内容
            String text = mblog.getStr("text", "");
            if (text.isEmpty()) {
                return null;
            }
            text = cleanHtmlTags(text);
            
            NewsArticleDTO dto = new NewsArticleDTO();
            dto.setUniqueKey(generateUniqueKey("weibo_search", mid + "_" + System.currentTimeMillis()));
            dto.setTitle(truncate(text, 100));
            dto.setSummary(truncate(text, 200));
            
            // 微博链接
            dto.setContentUrl("https://m.weibo.cn/detail/" + mid);
            
            // 作者信息
            JSONObject user = mblog.getJSONObject("user");
            if (user != null) {
                dto.setAuthor(user.getStr("screen_name", "微博用户"));
            }
            
            dto.setCategoryId(1); // 头条分类
            dto.setSourcePlatform("微博");
            dto.setPublishTime(LocalDateTime.now());
            
            // 热度值（转发数 + 评论数 + 点赞数）
            int reposts = mblog.getInt("reposts_count", 0);
            int comments = mblog.getInt("comments_count", 0);
            int attitudes = mblog.getInt("attitudes_count", 0);
            dto.setHotValue(reposts + comments + attitudes);
            
            return dto;
            
        } catch (Exception e) {
            log.error("[微博] 解析搜索结果失败", e);
            return null;
        }
    }
    
    /**
     * 清理HTML标签
     */
    private String cleanHtmlTags(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.replaceAll("<[^>]+>", "");
    }
}