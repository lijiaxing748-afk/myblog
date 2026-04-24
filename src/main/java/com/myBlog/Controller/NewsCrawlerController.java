package com.myBlog.Controller;

import com.myBlog.Crawler.NewsCrawlerService;
import com.myBlog.Vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 新闻爬虫控制器
 * 提供手动触发爬取和状态查询接口
 */
@RestController
@RequestMapping("/api/news/crawler")
@Tag(name = "新闻爬虫", description = "新闻热点爬取管理接口")
@Slf4j
public class NewsCrawlerController {

    @Autowired
    private NewsCrawlerService newsCrawlerService;

    /**
     * 手动触发全平台爬取
     */
    @PostMapping("/crawl-all")
    @Operation(summary = "全平台爬取", description = "手动触发所有平台的新闻爬取")
    public Result<Map<String, Object>> crawlAll() {
        try {
            Map<String, Object> result = newsCrawlerService.crawlAll();
            return Result.success(result);
        } catch (Exception e) {
            log.error("手动爬取失败", e);
            return Result.fail("爬取失败: " + e.getMessage());
        }
    }

    /**
     * 爬取指定平台
     */
    @PostMapping("/crawl/{platform}")
    @Operation(summary = "指定平台爬取", description = "手动触发指定平台的新闻爬取")
    public Result<Map<String, Object>> crawlPlatform(
            @Parameter(description = "平台名称(微博/B站/知乎/百度/头条/抖音)")
            @PathVariable String platform) {
        try {
            Map<String, Object> result = newsCrawlerService.crawlPlatform(platform);
            return Result.success(result);
        } catch (Exception e) {
            log.error("爬取平台 [{}] 失败", platform, e);
            return Result.fail("爬取失败: " + e.getMessage());
        }
    }

    /**
     * 获取可用平台列表
     */
    @GetMapping("/platforms")
    @Operation(summary = "获取可用平台", description = "获取所有支持爬取的平台列表")
    public Result<List<String>> getAvailablePlatforms() {
        return Result.success(newsCrawlerService.getAvailablePlatforms());
    }

    /**
     * 根据关键字爬取新闻
     */
    @PostMapping("/crawl-by-keyword")
    @Operation(summary = "关键字爬取", description = "根据关键字从各大平台实时爬取新闻")
    public Result<Map<String, Object>> crawlByKeyword(
            @Parameter(description = "搜索关键字", required = true)
            @RequestParam String keyword,
            @Parameter(description = "平台列表，逗号分隔（可选）")
            @RequestParam(required = false) String platforms,
            @Parameter(description = "每个平台最大返回数量（可选，默认10）")
            @RequestParam(required = false, defaultValue = "10") Integer maxResults) {
        
        // 参数验证
        if (keyword == null || keyword.trim().isEmpty()) {
            return Result.fail("关键字不能为空");
        }
        
        // 解析平台列表
        List<String> platformList = null;
        if (platforms != null && !platforms.isEmpty()) {
            platformList = Arrays.asList(platforms.split(","));
        }
        
        try {
            Map<String, Object> result = newsCrawlerService.crawlByKeyword(
                keyword.trim(), 
                platformList, 
                maxResults
            );
            return Result.success(result);
        } catch (Exception e) {
            log.error("关键字爬取失败: keyword={}", keyword, e);
            return Result.fail("爬取失败: " + e.getMessage());
        }
    }
}