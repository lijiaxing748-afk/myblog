package com.myBlog.Crawler;

import com.myBlog.Dto.NewsArticleDTO;
import com.myBlog.Service.AiKeywordExpansionService;
import com.myBlog.Service.NewsArticleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NewsCrawlerService {

    private static final int PLATFORM_TIMEOUT_SEC = 15;
    private static final int PER_PLATFORM_MAX = 20;
    private static final String CRAWL_STATE_PREFIX = "news:crawling:";

    @Autowired
    private List<AbstractNewsCrawler> crawlers;

    @Autowired
    private NewsArticleService newsArticleService;

    @Autowired
    private AiKeywordExpansionService keywordExpansionService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private final ExecutorService executorService = Executors.newFixedThreadPool(6);

    /**
     * 检查某个关键词是否正在爬取中
     */
    public boolean isCrawling(String keyword) {
        try {
            String key = CRAWL_STATE_PREFIX + keyword.hashCode();
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取上次爬取结果（存在Redis中）
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getLastCrawlResult(String keyword) {
        try {
            String key = CRAWL_STATE_PREFIX + "result:" + keyword.hashCode();
            Object result = redisTemplate.opsForValue().get(key);
            if (result instanceof Map) {
                return (Map<String, Object>) result;
            }
        } catch (Exception e) {
            log.debug("获取爬取结果缓存失败: {}", e.getMessage());
        }
        return null;
    }

    public Map<String, Object> crawlAll() {
        log.info("========== 开始全平台新闻爬取 ==========");
        long startTime = System.currentTimeMillis();

        Map<String, Object> result = new LinkedHashMap<>();
        List<Map<String, Object>> platformResults = new ArrayList<>();
        int totalSuccess = 0;
        int totalFail = 0;

        List<Future<CrawlResult>> futures = new ArrayList<>();
        for (AbstractNewsCrawler crawler : crawlers) {
            futures.add(executorService.submit(() -> {
                String platform = crawler.getPlatformName();
                List<NewsArticleDTO> articles = crawler.crawl();
                return new CrawlResult(platform, articles);
            }));
        }

        for (Future<CrawlResult> future : futures) {
            try {
                CrawlResult crawlResult = future.get(PLATFORM_TIMEOUT_SEC, TimeUnit.SECONDS);
                int saved = saveArticles(crawlResult.articles);
                int failed = crawlResult.articles.size() - saved;

                totalSuccess += saved;
                totalFail += failed;

                Map<String, Object> pr = new LinkedHashMap<>();
                pr.put("platform", crawlResult.platform);
                pr.put("crawled", crawlResult.articles.size());
                pr.put("saved", saved);
                pr.put("failed", failed);
                platformResults.add(pr);

                log.info("[{}] 爬取 {} 条, 入库 {} 条",
                        crawlResult.platform, crawlResult.articles.size(), saved);
            } catch (TimeoutException e) {
                log.warn("平台爬取超时({}s)，跳过", PLATFORM_TIMEOUT_SEC);
                totalFail++;
            } catch (Exception e) {
                log.error("获取爬取结果异常: {}", e.getMessage());
                totalFail++;
            }
        }

        long costTime = System.currentTimeMillis() - startTime;

        result.put("totalSuccess", totalSuccess);
        result.put("totalFail", totalFail);
        result.put("costTimeMs", costTime);
        result.put("platforms", platformResults);

        log.info("========== 全平台爬取完成, 共入库 {} 条, 耗时 {}ms ==========", totalSuccess, costTime);

        newsArticleService.cleanupOldData();

        return result;
    }

    public Map<String, Object> crawlPlatform(String platformName) {
        AbstractNewsCrawler crawler = crawlers.stream()
                .filter(c -> c.getPlatformName().equals(platformName))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到平台: " + platformName));

        log.info("开始爬取平台: {}", platformName);
        List<NewsArticleDTO> articles = crawler.crawl();
        int saved = saveArticles(articles);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("platform", platformName);
        result.put("crawled", articles.size());
        result.put("saved", saved);
        result.put("failed", articles.size() - saved);
        return result;
    }

    public List<String> getAvailablePlatforms() {
        return crawlers.stream()
                .map(AbstractNewsCrawler::getPlatformName)
                .collect(Collectors.toList());
    }

    /**
     * 异步关键字爬取：后台运行，不阻塞请求
     * 爬取状态和结果通过Redis追踪
     */
    @Async
    public void crawlByKeywordAsync(String keyword, List<String> platforms) {
        String stateKey = CRAWL_STATE_PREFIX + keyword.hashCode();
        String resultKey = CRAWL_STATE_PREFIX + "result:" + keyword.hashCode();

        try {
            // 标记爬取中（60s自动过期，防止死锁）
            redisTemplate.opsForValue().set(stateKey, "crawling", 60, java.util.concurrent.TimeUnit.SECONDS);
        } catch (Exception e) {
            log.debug("Redis状态设置失败: {}", e.getMessage());
        }

        try {
            Map<String, Object> result = doCrawlByKeyword(keyword, platforms);

            // 存储爬取结果到Redis（5分钟过期）
            try {
                redisTemplate.opsForValue().set(resultKey, result, 5, java.util.concurrent.TimeUnit.MINUTES);
            } catch (Exception e) {
                log.debug("Redis结果缓存失败: {}", e.getMessage());
            }
        } finally {
            // 移除爬取中状态
            try {
                redisTemplate.delete(stateKey);
            } catch (Exception e) {
                log.debug("Redis状态清除失败: {}", e.getMessage());
            }
        }
    }

    /**
     * 同步关键字爬取（供 crawl-by-keyword 接口直接调用）
     */
    public Map<String, Object> crawlByKeyword(String keyword, List<String> platforms, Integer maxResults) {
        return doCrawlByKeyword(keyword, platforms);
    }

    /**
     * 核心爬取逻辑
     * 所有 keyword×platform 一次性并行，整体超时30s
     */
    private Map<String, Object> doCrawlByKeyword(String keyword, List<String> platforms) {
        long startTime = System.currentTimeMillis();

        log.info("========== 开始关键字爬取: keyword={} ==========", keyword);

        List<String> expandedKeywords = keywordExpansionService.expandKeywords(keyword);
        log.info("关键词扩展: 原始={}, 扩展后={}", keyword, expandedKeywords);

        if (platforms == null || platforms.isEmpty()) {
            platforms = getAvailablePlatforms();
        }

        // 所有 keyword × platform 一次性并行提交
        List<Future<PlatformCrawlResult>> allFutures = new ArrayList<>();
        for (String kw : expandedKeywords) {
            for (String platformName : platforms) {
                allFutures.add(executorService.submit(() ->
                    crawlPlatformByKeyword(platformName, kw, PER_PLATFORM_MAX)
                ));
            }
        }

        // 整体超时30s
        long deadline = System.currentTimeMillis() + 30_000L;
        int totalArticles = 0;
        Map<String, Integer> platformArticleCounts = new LinkedHashMap<>();
        Map<String, String> platformStatuses = new LinkedHashMap<>();

        for (Future<PlatformCrawlResult> future : allFutures) {
            long remaining = deadline - System.currentTimeMillis();
            if (remaining <= 0) {
                future.cancel(true);
                continue;
            }
            try {
                PlatformCrawlResult pr = future.get(
                    Math.min(remaining, PLATFORM_TIMEOUT_SEC * 1000L), TimeUnit.MILLISECONDS);

                if (pr.success) {
                    totalArticles += pr.articleCount;
                    platformArticleCounts.merge(pr.platformName, pr.articleCount, Integer::sum);
                    platformStatuses.put(pr.platformName, "success");
                } else {
                    platformStatuses.putIfAbsent(pr.platformName, "failed");
                }
            } catch (TimeoutException e) {
                future.cancel(true);
            } catch (Exception e) {
                log.warn("获取爬取结果异常: {}", e.getMessage());
            }
        }

        // 构建前端 platformResults
        List<Map<String, Object>> platformResults = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : platformArticleCounts.entrySet()) {
            Map<String, Object> pr = new LinkedHashMap<>();
            pr.put("platform", entry.getKey());
            pr.put("count", entry.getValue());
            pr.put("status", "success");
            platformResults.add(pr);
        }
        for (Map.Entry<String, String> entry : platformStatuses.entrySet()) {
            if (!platformArticleCounts.containsKey(entry.getKey())) {
                Map<String, Object> pr = new LinkedHashMap<>();
                pr.put("platform", entry.getKey());
                pr.put("count", 0);
                pr.put("status", "failed");
                platformResults.add(pr);
            }
        }

        long totalDuration = System.currentTimeMillis() - startTime;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalArticles", totalArticles);
        result.put("duration", totalDuration);
        result.put("platformResults", platformResults);
        result.put("expandedKeywords", expandedKeywords);

        log.info("========== 关键字爬取完成: keyword={}, total={}, duration={}ms ==========",
            keyword, totalArticles, totalDuration);

        newsArticleService.cleanupOldData();

        return result;
    }

    private PlatformCrawlResult crawlPlatformByKeyword(String platformName, String keyword, Integer maxResults) {
        long platformStart = System.currentTimeMillis();

        try {
            AbstractNewsCrawler crawler = crawlers.stream()
                .filter(c -> c.getPlatformName().equals(platformName))
                .findFirst()
                .orElse(null);

            if (crawler == null) {
                return new PlatformCrawlResult(platformName, false, 0,
                    System.currentTimeMillis() - platformStart, "不支持的平台");
            }

            List<NewsArticleDTO> articles = crawler.searchByKeyword(keyword, maxResults);
            int savedCount = saveArticles(articles);

            return new PlatformCrawlResult(platformName, true, savedCount,
                System.currentTimeMillis() - platformStart, null);

        } catch (Exception e) {
            log.error("[{}] 关键字爬取异常: keyword={}, error={}", platformName, keyword, e.getMessage());
            return new PlatformCrawlResult(platformName, false, 0,
                System.currentTimeMillis() - platformStart, e.getMessage());
        }
    }

    private int saveArticles(List<NewsArticleDTO> articles) {
        if (articles == null || articles.isEmpty()) {
            return 0;
        }

        int saved = 0;
        for (NewsArticleDTO dto : articles) {
            try {
                newsArticleService.saveOrUpdateArticle(dto);
                saved++;
            } catch (Exception e) {
                log.warn("保存文章失败 [{}]: {}", dto.getTitle(), e.getMessage());
            }
        }
        return saved;
    }

    private static class PlatformCrawlResult {
        String platformName;
        boolean success;
        int articleCount;
        long duration;
        String errorMessage;

        PlatformCrawlResult(String platformName, boolean success, int articleCount,
                           long duration, String errorMessage) {
            this.platformName = platformName;
            this.success = success;
            this.articleCount = articleCount;
            this.duration = duration;
            this.errorMessage = errorMessage;
        }
    }

    private static class CrawlResult {
        String platform;
        List<NewsArticleDTO> articles;

        CrawlResult(String platform, List<NewsArticleDTO> articles) {
            this.platform = platform;
            this.articles = articles;
        }
    }
}
