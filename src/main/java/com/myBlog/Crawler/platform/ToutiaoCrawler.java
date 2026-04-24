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
 * 头条热榜爬虫
 * API: https://www.toutiao.com/hot-event/hot-board/?origin=toutiao_pc
 */
@Slf4j
@Component
public class ToutiaoCrawler extends AbstractNewsCrawler {

    @Override
    public String getPlatformName() {
        return "头条";
    }

    @Override
    protected String getApiUrl() {
        return "https://www.toutiao.com/hot-event/hot-board/?origin=toutiao_pc";
    }

    @Override
    protected String doRequest() {
        return HttpRequest.get(getApiUrl())
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .header("Accept", "application/json, text/plain, */*")
                .header("Referer", "https://www.toutiao.com/")
                .timeout(10000)
                .execute()
                .body();
    }

    @Override
    protected List<NewsArticleDTO> parseResponse(JSONObject responseJson) {
        List<NewsArticleDTO> articles = new ArrayList<>();

        JSONArray data = responseJson.getJSONArray("data");
        if (data == null) return articles;

        for (int i = 0; i < Math.min(data.size(), 30); i++) {
            JSONObject item = data.getJSONObject(i);
            if (item == null) continue;

            String title = item.getStr("Title", "");
            if (title.isEmpty()) continue;

            String clusterIdStr = item.getStr("ClusterIdStr", String.valueOf(i));

            NewsArticleDTO dto = new NewsArticleDTO();
            dto.setUniqueKey(generateUniqueKey("toutiao", clusterIdStr));
            dto.setTitle(title);

            // 摘要
            dto.setSummary(truncate(title, 200));

            // 链接
            String url = item.getStr("Url", "");
            dto.setContentUrl(url.isEmpty() ? "https://www.toutiao.com/trending/" + clusterIdStr + "/" : url);

            // 封面图
            JSONObject image = item.getJSONObject("Image");
            if (image != null) {
                dto.setCoverImage(image.getStr("url", ""));
            }

            dto.setCategoryId(1); // 头条分类
            dto.setSourcePlatform("头条");
            dto.setAuthor("今日头条");
            dto.setPublishTime(LocalDateTime.now());

            // 热度值
            Integer hotValue = item.getInt("HotValue", 0);
            dto.setHotValue(hotValue);

            articles.add(dto);
        }

        return articles;
    }

    /**
     * 根据关键字搜索头条
     */
    @Override
    public List<NewsArticleDTO> searchByKeyword(String keyword, Integer maxResults) {
        List<NewsArticleDTO> articles = new ArrayList<>();
        
        if (maxResults == null || maxResults <= 0) {
            maxResults = 30;  // 增加默认值到30
        }
        
        try {
            // 头条搜索API
            String encodedKeyword = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
            String url = String.format(
                "https://www.toutiao.com/api/search/content/?keyword=%s&format=json&offset=0&count=%d",
                encodedKeyword, maxResults
            );
            
            log.info("[头条] 开始关键字搜索: keyword={}, maxResults={}", keyword, maxResults);
            
            String responseBody = HttpRequest.get(url)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .header("Accept", "application/json, text/plain, */*")
                .header("Referer", "https://www.toutiao.com/search/")
                .timeout(10000)
                .execute()
                .body();
            
            if (responseBody == null || responseBody.isEmpty()) {
                log.warn("[头条] 搜索响应为空: keyword={}", keyword);
                return articles;
            }
            
            JSONObject json = new JSONObject(responseBody);
            
            // 检查返回码
            Integer statusCode = json.getInt("status_code", -1);
            if (statusCode != 0) {
                log.error("[头条] 搜索失败: status_code={}", statusCode);
                return articles;
            }
            
            JSONArray data = json.getJSONArray("data");
            if (data == null || data.isEmpty()) {
                log.info("[头条] 未找到相关结果: keyword={}", keyword);
                return articles;
            }
            
            // 解析搜索结果
            int count = 0;
            for (int i = 0; i < data.size() && count < maxResults; i++) {
                JSONObject item = data.getJSONObject(i);
                if (item == null) continue;
                
                NewsArticleDTO dto = parseSearchResult(item);
                if (dto != null) {
                    articles.add(dto);
                    count++;
                }
            }
            
            log.info("[头条] 关键字搜索完成: keyword={}, count={}", keyword, articles.size());
            
        } catch (Exception e) {
            log.error("[头条] 关键字搜索失败: keyword={}", keyword, e);
        }
        
        return articles;
    }
    
    /**
     * 解析头条搜索结果
     */
    private NewsArticleDTO parseSearchResult(JSONObject item) {
        try {
            // 获取文章信息
            String title = item.getStr("title", "");
            if (title.isEmpty()) {
                return null;
            }
            
            String articleUrl = item.getStr("article_url", "");
            if (articleUrl.isEmpty()) {
                return null;
            }
            
            NewsArticleDTO dto = new NewsArticleDTO();
            
            // 生成唯一键（使用URL作为标识）
            String uniqueKey = generateUniqueKey("toutiao_search", 
                articleUrl.hashCode() + "_" + System.currentTimeMillis());
            dto.setUniqueKey(uniqueKey);
            
            dto.setTitle(title);
            
            // 摘要
            String abstractText = item.getStr("abstract", "");
            dto.setSummary(truncate(abstractText, 200));
            
            // 链接
            dto.setContentUrl(articleUrl);
            
            // 封面图
            String imageList = item.getStr("image_list", "");
            if (!imageList.isEmpty()) {
                try {
                    JSONArray images = new JSONArray(imageList);
                    if (!images.isEmpty()) {
                        JSONObject firstImage = images.getJSONObject(0);
                        if (firstImage != null) {
                            dto.setCoverImage(firstImage.getStr("url", ""));
                        }
                    }
                } catch (Exception e) {
                    // 忽略图片解析错误
                }
            }
            
            // 作者信息
            String source = item.getStr("source", "");
            dto.setAuthor(source.isEmpty() ? "今日头条" : source);
            
            dto.setCategoryId(1); // 头条分类
            dto.setSourcePlatform("头条");
            dto.setPublishTime(LocalDateTime.now());
            
            // 热度值
            dto.setHotValue(item.getInt("hot_value", 0));
            
            return dto;
            
        } catch (Exception e) {
            log.error("[头条] 解析搜索结果失败", e);
            return null;
        }
    }
}