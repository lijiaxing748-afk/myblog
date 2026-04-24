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
 * B站热门视频爬虫
 * API: https://api.bilibili.com/x/web-interface/popular
 */
@Slf4j
@Component
public class BilibiliCrawler extends AbstractNewsCrawler {

    @Override
    public String getPlatformName() {
        return "B站";
    }

    @Override
    protected String getApiUrl() {
        return "https://api.bilibili.com/x/web-interface/popular?ps=30&pn=1";
    }

    @Override
    protected String doRequest() {
        return HttpRequest.get(getApiUrl())
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .header("Accept", "application/json, text/plain, */*")
                .header("Referer", "https://www.bilibili.com/")
                .header("Origin", "https://www.bilibili.com")
                .header("Cookie", "buvid3=321F4352-3203-B429-5064-2F72020BC47932183infoc; b_nut=1762425232; _uuid=DA10941028-683C-8424-679A-822F8104D8BFA32150infoc; home_feed_column=5; buvid4=BC5E3D29-E880-7751-BA8D-B96353E3C2F033616-025110618-0tjdyrpgXMvzeq4FwQE1sw%3D%3D; buvid_fp=75421116a57425fb4da08434d2614db2; CURRENT_QUALITY=0; rpdid=|(u)~RuJRYJl0J'u~YkRklkJ~; browser_resolution=1536-825; DedeUserID=3546700568332747; DedeUserID__ckMd5=c9aac88381c678ea; theme-tip-show=SHOWED; CURRENT_FNVAL=4048; theme-avatar-tip-show=SHOWED; bili_ticket=eyJhbGciOiJIUzI1NiIsImtpZCI6InMwMyIsInR5cCI6IkpXVCJ9.eyJleHAiOjE3NzcxMjEzMzQsImlhdCI6MTc3Njg2MjA3NCwicGx0IjotMX0.okaA_axhGD4ErASdkYEYrx3kz_IGFX43G-DMnZVpCCE; bili_ticket_expires=1777121274; SESSDATA=bcda38f8%2C1792420305%2C66e66%2A41CjBA9BxkmCwkJSO-m8FssDS12_DY4UYmSX4ICy2SwCccdXPqPITdQmo3jThtrn8ZQvgSVlZ4RUh0WnpLekM2UXNQZ0hYb284RU1rdDc4UDRuOFd3MGwxa3dGejd2R2lqUnk1Mzhoc2NRZFhQTmhHRS05MlA2NFFOSkRjNnZ3SjFlOGNSaV9tbGxnIIEC; bili_jct=ed32e1853c2dccfa1478fb12c7ec1e1f; sid=7rlxg22o; bp_t_offset_3546700568332747=1194140060933423104; b_lsid=638A1CF4_19DB9602D74")
                .timeout(10000)
                .execute()
                .body();
    }

    @Override
    protected List<NewsArticleDTO> parseResponse(JSONObject responseJson) {
        List<NewsArticleDTO> articles = new ArrayList<>();

        JSONObject data = responseJson.getJSONObject("data");
        if (data == null) return articles;

        JSONArray list = data.getJSONArray("list");
        if (list == null) return articles;

        for (int i = 0; i < list.size(); i++) {
            JSONObject item = list.getJSONObject(i);
            if (item == null) continue;

            String title = item.getStr("title", "");
            if (title.isEmpty()) continue;

            String bvid = item.getStr("bvid", "");

            NewsArticleDTO dto = new NewsArticleDTO();
            dto.setUniqueKey(generateUniqueKey("bilibili", bvid));
            dto.setTitle(title);
            dto.setSummary(truncate(item.getStr("desc", ""), 200));

            // B站视频链接
            dto.setContentUrl("https://www.bilibili.com/video/" + bvid);

            // 封面图 - B站视频都有封面
            String coverImage = item.getStr("pic", "");
            if (coverImage == null || coverImage.isEmpty()) {
                log.warn("[B站] 视频 {} 封面图为空, bvid: {}", title, bvid);
                JSONObject pic_info = item.getJSONObject("pic_info");
                if (pic_info != null) {
                    coverImage = pic_info.getStr("img_url", "");
                }
            }
            // B站API返回的封面URL可能是 http:// 或 // 开头，需要统一转换为 https://
            if (coverImage != null && !coverImage.isEmpty()) {
                if (coverImage.startsWith("//")) {
                    coverImage = "https:" + coverImage;
                } else if (coverImage.startsWith("http://")) {
                    coverImage = coverImage.replaceFirst("^http://", "https://");
                }
            }
            dto.setCoverImage(coverImage);
            
            if (log.isDebugEnabled()) {
                log.debug("[B站] 视频封面: {}, URL: {}", title, coverImage);
            }

            // 作者信息
            JSONObject owner = item.getJSONObject("owner");
            if (owner != null) {
                dto.setAuthor(owner.getStr("name", ""));
            }

            dto.setCategoryId(4); // 娱乐分类
            dto.setSourcePlatform("B站");
            
            // 使用B站视频的发布时间（尝试多个可能的字段名）
            long pubdate = 0L;
            if (item.containsKey("pubdate")) {
                pubdate = item.getLong("pubdate", 0L);
            } else if (item.containsKey("created")) {
                pubdate = item.getLong("created", 0L);
            } else if (item.containsKey("ctime")) {
                pubdate = item.getLong("ctime", 0L);
            }
            
            if (pubdate > 0) {
                dto.setPublishTime(LocalDateTime.ofInstant(
                    java.time.Instant.ofEpochSecond(pubdate), 
                    java.time.ZoneId.systemDefault()
                ));
                log.debug("[B站] 视频发布时间: {}, pubdate={}", title, pubdate);
            } else {
                dto.setPublishTime(LocalDateTime.now());
                log.warn("[B站] 未找到发布时间字段，使用当前时间: {}", title);
            }

            // 播放量作为热度值
            JSONObject stat = item.getJSONObject("stat");
            if (stat != null) {
                dto.setHotValue(stat.getInt("view", 0));
            }

            articles.add(dto);
        }

        return articles;
    }

    /**
     * 根据关键字搜索B站视频
     */
    @Override
    public List<NewsArticleDTO> searchByKeyword(String keyword, Integer maxResults) {
        List<NewsArticleDTO> articles = new ArrayList<>();
        
        if (maxResults == null || maxResults <= 0) {
            maxResults = 30;  // 增加默认值到30
        }
        
        try {
            // B站搜索API
            String encodedKeyword = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
            String url = String.format(
                "https://api.bilibili.com/x/web-interface/search/type?search_type=video&keyword=%s&page=1&page_size=%d",
                encodedKeyword, maxResults
            );
            
            log.info("【爬虫】[B站] 开始关键字搜索: keyword={}, maxResults={}", keyword, maxResults);
            
            String responseBody = HttpRequest.get(url)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .header("Accept", "application/json, text/plain, */*")
                .header("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8")
                .header("Referer", "https://www.bilibili.com/")
                .header("Origin", "https://www.bilibili.com")
                .header("Sec-Fetch-Dest", "empty")
                .header("Sec-Fetch-Mode", "cors")
                .header("Sec-Fetch-Site", "same-site")
                .header("Cookie", "buvid3=321F4352-3203-B429-5064-2F72020BC47932183infoc; b_nut=1762425232; _uuid=DA10941028-683C-8424-679A-822F8104D8BFA32150infoc; home_feed_column=5; buvid4=BC5E3D29-E880-7751-BA8D-B96353E3C2F033616-025110618-0tjdyrpgXMvzeq4FwQE1sw%3D%3D; buvid_fp=75421116a57425fb4da08434d2614db2; CURRENT_QUALITY=0; rpdid=|(u)~RuJRYJl0J'u~YkRklkJ~; browser_resolution=1536-825; DedeUserID=3546700568332747; DedeUserID__ckMd5=c9aac88381c678ea; theme-tip-show=SHOWED; CURRENT_FNVAL=4048; theme-avatar-tip-show=SHOWED; bili_ticket=eyJhbGciOiJIUzI1NiIsImtpZCI6InMwMyIsInR5cCI6IkpXVCJ9.eyJleHAiOjE3NzcxMjEzMzQsImlhdCI6MTc3Njg2MjA3NCwicGx0IjotMX0.okaA_axhGD4ErASdkYEYrx3kz_IGFX43G-DMnZVpCCE; bili_ticket_expires=1777121274; SESSDATA=bcda38f8%2C1792420305%2C66e66%2A41CjBA9BxkmCwkJSO-m8FssDS12_DY4UYmSX4ICy2SwCccdXPqPITdQmo3jThtrn8ZQvgSVlZ4RUh0WnpLekM2UXNQZ0hYb284RU1rdDc4UDRuOFd3MGwxa3dGejd2R2lqUnk1Mzhoc2NRZFhQTmhHRS05MlA2NFFOSkRjNnZ3SjFlOGNSaV9tbGxnIIEC; bili_jct=ed32e1853c2dccfa1478fb12c7ec1e1f; sid=7rlxg22o; bp_t_offset_3546700568332747=1194140060933423104; b_lsid=638A1CF4_19DB9602D74")
                .timeout(15000)
                .execute()
                .body();
            
            if (responseBody == null || responseBody.isEmpty()) {
                log.warn("[B站] 搜索响应为空: keyword={}", keyword);
                return articles;
            }
            
            JSONObject json = new JSONObject(responseBody);
            
            // 检查返回码
            if (json.getInt("code", -1) != 0) {
                log.error("[B站] 搜索失败: code={}, message={}", json.getInt("code"), json.getStr("message"));
                return articles;
            }
            
            JSONObject data = json.getJSONObject("data");
            if (data == null) {
                log.warn("[B站] 搜索结果为空: keyword={}", keyword);
                return articles;
            }
            
            JSONArray results = data.getJSONArray("result");
            if (results == null || results.isEmpty()) {
                log.info("[B站] 未找到相关视频: keyword={}", keyword);
                return articles;
            }
            
            // 解析搜索结果
            int count = 0;
            for (int i = 0; i < results.size() && count < maxResults; i++) {
                JSONObject video = results.getJSONObject(i);
                if (video == null) continue;
                
                NewsArticleDTO dto = parseSearchResult(video, keyword);
                if (dto != null) {
                    articles.add(dto);
                    count++;
                }
            }
            
            log.info("[B站] 关键字搜索完成: keyword={}, count={}", keyword, articles.size());
            
        } catch (Exception e) {
            log.error("[B站] 关键字搜索失败: keyword={}", keyword, e);
        }
        
        return articles;
    }
    
    /**
     * 解析B站搜索结果
     */
    private NewsArticleDTO parseSearchResult(JSONObject video, String keyword) {
        try {
            String bvid = video.getStr("bvid", "");
            if (bvid.isEmpty()) {
                return null;
            }
            
            // 标题（可能包含HTML标签，需要清理）
            String title = video.getStr("title", "");
            title = cleanHtmlTags(title);
            
            if (title.isEmpty()) {
                return null;
            }
            
            NewsArticleDTO dto = new NewsArticleDTO();
            dto.setUniqueKey(generateUniqueKey("bilibili_search", bvid + "_" + System.currentTimeMillis()));
            dto.setTitle(title);
            
            // 摘要
            String description = video.getStr("description", "");
            dto.setSummary(truncate(description, 200));
            
            // 视频链接
            dto.setContentUrl("https://www.bilibili.com/video/" + bvid);
            
            // 封面图（确保HTTPS）
            String coverImage = video.getStr("pic", "");
            if (coverImage != null && !coverImage.isEmpty()) {
                if (coverImage.startsWith("//")) {
                    coverImage = "https:" + coverImage;
                } else if (coverImage.startsWith("http://")) {
                    coverImage = coverImage.replaceFirst("^http://", "https://");
                }
            }
            dto.setCoverImage(coverImage);
            
            // 作者信息
            String author = video.getStr("author", "");
            if (author.isEmpty()) {
                JSONObject owner = video.getJSONObject("owner");
                if (owner != null) {
                    author = owner.getStr("name", "");
                }
            }
            dto.setAuthor(author);
            
            dto.setCategoryId(4); // 娱乐分类
            dto.setSourcePlatform("B站");
            
            // 使用B站视频的发布时间（pubdate是Unix时间戳）
            long pubdate = video.getLong("pubdate", 0L);
            if (pubdate > 0) {
                dto.setPublishTime(LocalDateTime.ofInstant(
                    java.time.Instant.ofEpochSecond(pubdate), 
                    java.time.ZoneId.systemDefault()
                ));
            } else {
                dto.setPublishTime(LocalDateTime.now());
            }
            
            // 热度计算（播放量 + 点赞数）
            int playCount = video.getInt("play", 0);
            int likes = video.getInt("likes", 0);
            dto.setHotValue(playCount);
            
            return dto;
            
        } catch (Exception e) {
            log.error("[B站] 解析搜索结果失败", e);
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
        // 移除HTML标签
        return text.replaceAll("<[^>]+>", "");
    }
}