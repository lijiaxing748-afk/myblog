package com.myBlog.Controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.myBlog.Crawler.NewsCrawlerService;
import com.myBlog.Dao.NewsArticle;
import com.myBlog.Dto.NewsArticleDTO;
import com.myBlog.Service.NewsArticleService;
import com.myBlog.Vo.NewsArticleDetailVO;
import com.myBlog.Vo.NewsArticleListVO;
import com.myBlog.Vo.NewsHotRankingVO;
import com.myBlog.Vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/news")
@Tag(name = "新闻管理", description = "新闻文章的增删改查接口")
@Slf4j
public class NewsArticleController {

    @Autowired
    private NewsArticleService newsArticleService;

    @Autowired
    private NewsCrawlerService newsCrawlerService;

    @PostMapping
    @Operation(summary = "保存或更新新闻", description = "根据uniqueKey自动判断是新增还是更新")
    public Result<NewsArticle> saveOrUpdateArticle(@RequestBody NewsArticleDTO dto) {
        try {
            if (dto.getUniqueKey() == null || dto.getUniqueKey().isEmpty()) {
                return Result.fail("uniqueKey不能为空");
            }
            if (dto.getTitle() == null || dto.getTitle().isEmpty()) {
                return Result.fail("标题不能为空");
            }

            NewsArticle article = newsArticleService.saveOrUpdateArticle(dto);
            return Result.success(article);
        } catch (Exception e) {
            log.error("保存或更新新闻失败", e);
            return Result.fail("操作失败: " + e.getMessage());
        }
    }

    /**
     * 分页查询新闻列表
     * 关键字搜索：异步触发爬取 + 立即返回DB已有数据（不阻塞）
     * 普通浏览：一周内200条，时间优先
     */
    @GetMapping("/list")
    @Operation(summary = "分页查询新闻列表", description = "关键字搜索时异步爬取不阻塞，立即返回DB数据。普通浏览返回一周内200条")
    public Result<Map<String, Object>> listArticles(
            @Parameter(description = "分类ID") @RequestParam(required = false) Integer categoryId,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "来源平台") @RequestParam(required = false) String sourcePlatform,
            @Parameter(description = "开始时间") @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(required = false) Integer size) {
        try {
            boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();

            if (size == null) {
                size = hasKeyword ? 50 : 200;
            }

            boolean crawling = false;

            if (hasKeyword) {
                keyword = keyword.trim();
                // 异步触发爬取（不阻塞请求）
                if (!newsCrawlerService.isCrawling(keyword)) {
                    List<String> platformList = sourcePlatform != null
                            ? java.util.Arrays.asList(sourcePlatform.split(",")) : null;
                    newsCrawlerService.crawlByKeywordAsync(keyword, platformList);
                    crawling = true;
                    log.info("已触发异步爬取: keyword={}", keyword);
                } else {
                    crawling = true;
                    log.info("爬取进行中，直接返回DB数据: keyword={}", keyword);
                }
            } else {
                if (startTime == null) {
                    startTime = LocalDateTime.now().minusWeeks(1);
                }
            }

            IPage<NewsArticleListVO> result = newsArticleService.listArticles(
                    categoryId, keyword, sourcePlatform, startTime, endTime, page, size);

            // 返回数据 + 爬取状态
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("records", result.getRecords());
            response.put("total", result.getTotal());
            response.put("current", result.getCurrent());
            response.put("size", result.getSize());
            response.put("pages", result.getPages());
            response.put("crawling", crawling);

            // 附带上次爬取结果（如果有）
            if (hasKeyword) {
                Map<String, Object> lastCrawl = newsCrawlerService.getLastCrawlResult(keyword);
                if (lastCrawl != null) {
                    response.put("crawlInfo", lastCrawl);
                }
            }

            return Result.success(response);
        } catch (Exception e) {
            log.error("查询新闻列表失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取新闻详情", description = "根据ID获取新闻详细信息,并增加阅读量")
    public Result<NewsArticleDetailVO> getArticleDetail(@PathVariable Long id) {
        try {
            NewsArticleDetailVO vo = newsArticleService.getArticleDetail(id);
            newsArticleService.incrementViewCount(id);
            return Result.success(vo);
        } catch (Exception e) {
            log.error("获取新闻详情失败, id: {}", id, e);
            return Result.fail("获取详情失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除新闻", description = "逻辑删除新闻")
    public Result<String> deleteArticle(@PathVariable Long id) {
        try {
            boolean success = newsArticleService.deleteArticle(id);
            if (success) {
                return Result.success("删除成功");
            } else {
                return Result.fail("删除失败");
            }
        } catch (Exception e) {
            log.error("删除新闻失败, id: {}", id, e);
            return Result.fail("删除失败: " + e.getMessage());
        }
    }

    @GetMapping("/hot-ranking")
    @Operation(summary = "获取热门新闻排行榜", description = "按热度得分降序排列")
    public Result<List<NewsHotRankingVO>> getHotRanking(
            @Parameter(description = "返回数量") @RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<NewsHotRankingVO> ranking = newsArticleService.getHotRanking(limit);
            return Result.success(ranking);
        } catch (Exception e) {
            log.error("获取热门排行榜失败", e);
            return Result.fail("获取失败: " + e.getMessage());
        }
    }

    @GetMapping("/latest")
    @Operation(summary = "更新热点", description = "先爬取各平台热点榜，然后返回200条一周内的热点新闻")
    public Result<Map<String, Object>> getLatestNews(
            @Parameter(description = "返回数量（默认200）") @RequestParam(defaultValue = "200") Integer limit) {
        try {
            log.info("开始更新热点，触发全平台爬取...");
            Map<String, Object> crawlResult = newsCrawlerService.crawlAll();

            List<NewsArticleListVO> articles = newsArticleService.getLatestNews(limit);

            if (articles.size() < limit) {
                log.warn("爬取完成但返回数据不足: 期望={}, 实际={}", limit, articles.size());
            }

            Map<String, Object> result = new java.util.HashMap<>();
            result.put("crawlInfo", crawlResult);
            result.put("articles", articles);
            result.put("totalCount", articles.size());

            return Result.success(result);
        } catch (Exception e) {
            log.error("更新热点失败", e);
            try {
                List<NewsArticleListVO> fallbackArticles = newsArticleService.getLatestNews(limit);
                Map<String, Object> fallbackResult = new java.util.HashMap<>();
                fallbackResult.put("crawlInfo", Map.of("status", "failed", "message", e.getMessage()));
                fallbackResult.put("articles", fallbackArticles);
                fallbackResult.put("totalCount", fallbackArticles.size());
                fallbackResult.put("fallback", true);
                return Result.success(fallbackResult);
            } catch (Exception ex) {
                return Result.fail("更新失败: " + ex.getMessage());
            }
        }
    }

    /**
     * 关键字搜索：异步爬取 + 立即返回DB数据
     * 前端收到 crawling=true 时可3s后再请求一次获取爬取到的新数据
     */
    @GetMapping("/search")
    @Operation(summary = "关键字搜索", description = "异步爬取各平台，立即返回DB已有数据。crawling=true时可稍后刷新获取更多")
    public Result<Map<String, Object>> searchArticles(
            @Parameter(description = "搜索关键词", required = true) @RequestParam String keyword,
            @Parameter(description = "来源平台") @RequestParam(required = false) String sourcePlatform,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小（默认50）") @RequestParam(defaultValue = "50") Integer size) {
        try {
            keyword = keyword.trim();

            // 异步触发爬取
            boolean crawling = false;
            if (!newsCrawlerService.isCrawling(keyword)) {
                List<String> platformList = sourcePlatform != null
                        ? java.util.Arrays.asList(sourcePlatform.split(",")) : null;
                newsCrawlerService.crawlByKeywordAsync(keyword, platformList);
                crawling = true;
            } else {
                crawling = true;
            }

            // 立即查询DB已有数据
            IPage<NewsArticleListVO> result = newsArticleService.listArticles(
                    null, keyword, sourcePlatform, null, null, page, size);

            Map<String, Object> response = new java.util.HashMap<>();
            response.put("articles", result.getRecords());
            response.put("total", result.getTotal());
            response.put("page", result.getCurrent());
            response.put("size", result.getSize());
            response.put("crawling", crawling);

            Map<String, Object> lastCrawl = newsCrawlerService.getLastCrawlResult(keyword);
            if (lastCrawl != null) {
                response.put("crawlInfo", lastCrawl);
            }

            return Result.success(response);
        } catch (Exception e) {
            log.error("关键字搜索失败, keyword: {}", keyword, e);
            return Result.fail("搜索失败: " + e.getMessage());
        }
    }
}