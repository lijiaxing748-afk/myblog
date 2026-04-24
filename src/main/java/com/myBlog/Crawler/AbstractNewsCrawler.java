package com.myBlog.Crawler;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.myBlog.Dto.NewsArticleDTO;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;

/**
 * 新闻爬虫抽象基类
 * 提供公共HTTP请求逻辑和模板方法
 */
@Slf4j
public abstract class AbstractNewsCrawler {

    private static final int TIMEOUT = 8000;
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

    /**
     * 获取平台名称
     */
    public abstract String getPlatformName();

    /**
     * 获取API地址
     */
    protected abstract String getApiUrl();

    /**
     * 解析响应JSON，转换为DTO列表
     */
    protected abstract List<NewsArticleDTO> parseResponse(JSONObject responseJson);

    /**
     * 执行爬取
     */
    public List<NewsArticleDTO> crawl() {
        try {
            log.info("[{}] 开始爬取...", getPlatformName());
            String responseBody = doRequest();
            if (responseBody == null || responseBody.isEmpty()) {
                log.warn("[{}] 响应为空", getPlatformName());
                return Collections.emptyList();
            }

            JSONObject json = JSONUtil.parseObj(responseBody);
            List<NewsArticleDTO> articles = parseResponse(json);
            log.info("[{}] 爬取完成, 获取 {} 条新闻", getPlatformName(), articles.size());
            return articles;
        } catch (Exception e) {
            log.error("[{}] 爬取失败: {}", getPlatformName(), e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    /**
     * 执行HTTP请求，子类可重写以添加特殊Header
     */
    protected String doRequest() {
        HttpResponse response = HttpRequest.get(getApiUrl())
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json, text/plain, */*")
                .header("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8")
                .timeout(TIMEOUT)
                .execute();
        return response.body();
    }

    /**
     * 生成uniqueKey，用于去重
     */
    protected String generateUniqueKey(String platformPrefix, String id) {
        return platformPrefix + "_" + id;
    }

    /**
     * 截断字符串到指定长度
     */
    protected String truncate(String str, int maxLength) {
        if (str == null) return null;
        return str.length() > maxLength ? str.substring(0, maxLength) + "..." : str;
    }

    /**
     * 根据关键字搜索新闻（默认实现返回空列表，子类可选择性实现）
     * @param keyword 搜索关键字
     * @param maxResults 最大返回数量
     * @return 新闻文章列表
     */
    public List<NewsArticleDTO> searchByKeyword(String keyword, Integer maxResults) {
        log.warn("[{}] 未实现关键字搜索功能", getPlatformName());
        return Collections.emptyList();
    }
}