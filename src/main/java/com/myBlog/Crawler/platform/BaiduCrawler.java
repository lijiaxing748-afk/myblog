package com.myBlog.Crawler.platform;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.myBlog.Crawler.AbstractNewsCrawler;
import com.myBlog.Dto.NewsArticleDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 百度热搜爬虫
 * API: https://top.baidu.com/board?tab=realtime (解析页面中的JSON数据)
 */
@Slf4j
@Component
public class BaiduCrawler extends AbstractNewsCrawler {

    @Override
    public String getPlatformName() {
        return "百度";
    }

    @Override
    protected String getApiUrl() {
        return "https://top.baidu.com/board?tab=realtime";
    }

    @Override
    protected String doRequest() {
        String html = HttpRequest.get(getApiUrl())
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .header("Accept-Language", "zh-CN,zh;q=0.9")
                .timeout(10000)
                .execute()
                .body();

        // 从页面中提取JSON数据
        Pattern pattern = Pattern.compile("<!--s-data:(\\{.*?\\})-->", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(html);
        if (matcher.find()) {
            return matcher.group(1);
        }

        return "{}";
    }

    @Override
    protected List<NewsArticleDTO> parseResponse(JSONObject responseJson) {
        List<NewsArticleDTO> articles = new ArrayList<>();

        JSONObject data = responseJson.getJSONObject("data");
        if (data == null) return articles;

        JSONArray cards = data.getJSONArray("cards");
        if (cards == null || cards.isEmpty()) return articles;

        JSONObject firstCard = cards.getJSONObject(0);
        if (firstCard == null) return articles;

        JSONArray content = firstCard.getJSONArray("content");
        if (content == null) return articles;

        for (int i = 0; i < Math.min(content.size(), 30); i++) {
            JSONObject item = content.getJSONObject(i);
            if (item == null) continue;

            String word = item.getStr("word", "");
            if (word.isEmpty()) continue;

            NewsArticleDTO dto = new NewsArticleDTO();
            dto.setUniqueKey(generateUniqueKey("baidu", word));
            dto.setTitle(word);
            dto.setSummary(truncate(item.getStr("desc", ""), 200));

            // 链接
            String url = item.getStr("url", "");
            dto.setContentUrl(url.isEmpty() ? "https://www.baidu.com/s?wd=" + word : url);

            // 封面图
            dto.setCoverImage(item.getStr("img", ""));

            dto.setCategoryId(1); // 头条分类
            dto.setSourcePlatform("百度");
            dto.setAuthor("百度热搜");
            dto.setPublishTime(LocalDateTime.now());

            // 热度值
            Integer hotScore = item.getInt("hotScore", 0);
            dto.setHotValue(hotScore);

            articles.add(dto);
        }

        return articles;
    }

    /**
     * 根据关键字搜索百度
     */
    @Override
    public List<NewsArticleDTO> searchByKeyword(String keyword, Integer maxResults) {
        List<NewsArticleDTO> articles = new ArrayList<>();
        
        if (maxResults == null || maxResults <= 0) {
            maxResults = 30;  // 增加默认值到30
        }
        
        try {
            // 百度搜索API（使用资讯搜索）
            String encodedKeyword = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
            String url = String.format(
                "https://www.baidu.com/s?rtt=1&bsst=1&cl=2&tn=news&word=%s&rsv_bp=1&rsv_idx=1",
                encodedKeyword
            );
            
            log.info("[百度] 开始关键字搜索: keyword={}, maxResults={}", keyword, maxResults);
            
            // 由于百度搜索返回的是HTML，我们需要解析页面
            String html = HttpRequest.get(url)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .header("Accept-Language", "zh-CN,zh;q=0.9")
                .timeout(10000)
                .execute()
                .body();
            
            if (html == null || html.isEmpty()) {
                log.warn("[百度] 搜索响应为空: keyword={}", keyword);
                return articles;
            }
            
            // 尝试从HTML中提取JSON数据
            Pattern pattern = Pattern.compile("<!--s-data:(\\{.*?\\})-->", Pattern.DOTALL);
            Matcher matcher = pattern.matcher(html);
            
            if (!matcher.find()) {
                log.warn("[百度] 未找到搜索结果数据: keyword={}", keyword);
                return articles;
            }
            
            String jsonData = matcher.group(1);
            JSONObject json = JSONUtil.parseObj(jsonData);
            
            JSONArray resultList = json.getJSONArray("resultList");
            if (resultList == null || resultList.isEmpty()) {
                log.info("[百度] 未找到相关结果: keyword={}", keyword);
                return articles;
            }
            
            // 解析搜索结果
            int count = 0;
            for (int i = 0; i < resultList.size() && count < maxResults; i++) {
                JSONObject item = resultList.getJSONObject(i);
                if (item == null) continue;
                
                NewsArticleDTO dto = parseSearchResult(item);
                if (dto != null) {
                    articles.add(dto);
                    count++;
                }
            }
            
            log.info("[百度] 关键字搜索完成: keyword={}, count={}", keyword, articles.size());
            
        } catch (Exception e) {
            log.error("[百度] 关键字搜索失败: keyword={}", keyword, e);
        }
        
        return articles;
    }
    
    /**
     * 解析百度搜索结果
     */
    private NewsArticleDTO parseSearchResult(JSONObject item) {
        try {
            // 获取文章标题
            String title = item.getStr("title", "");
            if (title.isEmpty()) {
                return null;
            }
            
            // 清理HTML标签
            title = cleanHtmlTags(title);
            
            // 获取链接
            String url = item.getStr("url", "");
            if (url.isEmpty()) {
                return null;
            }
            
            NewsArticleDTO dto = new NewsArticleDTO();
            dto.setUniqueKey(generateUniqueKey("baidu_search", 
                url.hashCode() + "_" + System.currentTimeMillis()));
            dto.setTitle(title);
            
            // 摘要
            String abstractText = item.getStr("abstract", "");
            if (!abstractText.isEmpty()) {
                dto.setSummary(truncate(cleanHtmlTags(abstractText), 200));
            } else {
                dto.setSummary(truncate(title, 200));
            }
            
            // 链接
            dto.setContentUrl(url);
            
            // 封面图
            String image = item.getStr("image", "");
            if (!image.isEmpty()) {
                dto.setCoverImage(image);
            }
            
            // 作者/来源信息
            String source = item.getStr("source", "");
            dto.setAuthor(source.isEmpty() ? "百度搜索" : source);
            
            dto.setCategoryId(1); // 头条分类
            dto.setSourcePlatform("百度");
            dto.setPublishTime(LocalDateTime.now());
            
            // 热度值（如果有）
            dto.setHotValue(item.getInt("hotScore", 0));
            
            return dto;
            
        } catch (Exception e) {
            log.error("[百度] 解析搜索结果失败", e);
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