package com.myBlog.Crawler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 新闻爬虫定时任务
 * 每小时自动爬取各平台热点新闻
 */
@Component
@Slf4j
public class NewsCrawlerScheduler {

    @Autowired
    private NewsCrawlerService newsCrawlerService;

    /**
     * 每小时执行一次全平台爬取
     * cron: 秒 分 时 日 月 星期
     */
    @Scheduled(cron = "0 0 */1 * * ?")
    public void scheduledCrawl() {
        log.info("======== 定时爬取任务启动 ========");
        try {
            Map<String, Object> result = newsCrawlerService.crawlAll();
            log.info("定时爬取完成: 成功 {} 条, 失败 {} 条, 耗时 {}ms",
                    result.get("totalSuccess"),
                    result.get("totalFail"),
                    result.get("costTimeMs"));
        } catch (Exception e) {
            log.error("定时爬取任务异常: {}", e.getMessage(), e);
        }
    }

    /**
     * 应用启动后延迟30秒执行一次初始爬取
     */
    @Scheduled(initialDelay = 30000, fixedDelay = Long.MAX_VALUE)
    public void initialCrawl() {
        log.info("======== 初始爬取任务启动 ========");
        try {
            Map<String, Object> result = newsCrawlerService.crawlAll();
            log.info("初始爬取完成: 成功 {} 条", result.get("totalSuccess"));
        } catch (Exception e) {
            log.error("初始爬取任务异常: {}", e.getMessage(), e);
        }
    }
}