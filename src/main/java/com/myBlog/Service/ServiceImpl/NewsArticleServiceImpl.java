package com.myBlog.Service.ServiceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.myBlog.Dao.NewsArticle;
import com.myBlog.Dao.NewsCategory;
import com.myBlog.Dao.NewsHotMetrics;
import com.myBlog.Dto.NewsArticleDTO;
import com.myBlog.Mapper.NewsArticleMapper;
import com.myBlog.Mapper.NewsCategoryMapper;
import com.myBlog.Mapper.NewsHotMetricsMapper;
import com.myBlog.Service.NewsArticleService;
import com.myBlog.Vo.NewsArticleDetailVO;
import com.myBlog.Vo.NewsArticleListVO;
import com.myBlog.Vo.NewsHotRankingVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NewsArticleServiceImpl implements NewsArticleService {

    private static final String CACHE_PREFIX = "news:";
    private static final String CACHE_LIST_PREFIX = CACHE_PREFIX + "list:";
    private static final String CACHE_HOT_RANKING = CACHE_PREFIX + "hot_ranking:";
    private static final String CACHE_LATEST = CACHE_PREFIX + "latest:";
    private static final String DEDUP_SET_PREFIX = CACHE_PREFIX + "dedup:";

    @Autowired
    private NewsArticleMapper newsArticleMapper;

    @Autowired
    private NewsCategoryMapper newsCategoryMapper;

    @Autowired
    private NewsHotMetricsMapper newsHotMetricsMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public NewsArticle saveOrUpdateArticle(NewsArticleDTO dto) {
        NewsArticle existingArticle = newsArticleMapper.selectByUniqueKey(dto.getUniqueKey());

        if (existingArticle != null) {
            BeanUtils.copyProperties(dto, existingArticle);
            newsArticleMapper.updateById(existingArticle);
            log.debug("更新新闻文章成功, uniqueKey: {}", dto.getUniqueKey());
            clearNewsCache();
            return existingArticle;
        }

        // Redis快速去重：同平台+同标题 O(1) 检查
        if (isDuplicateByRedis(dto.getTitle(), dto.getSourcePlatform())) {
            log.warn("【Redis去重】跳过重复内容: title={}, platform={}", dto.getTitle(), dto.getSourcePlatform());
            return null;
        }

        // DB兜底去重（防止Redis丢失）
        NewsArticle duplicateArticle = findExactDuplicate(dto.getTitle(), dto.getSourcePlatform());
        if (duplicateArticle != null) {
            markDedupInRedis(dto.getTitle(), dto.getSourcePlatform());
            log.warn("【DB去重】跳过重复内容: title={}, platform={}", dto.getTitle(), dto.getSourcePlatform());
            return duplicateArticle;
        }

        NewsArticle article = new NewsArticle();
        BeanUtils.copyProperties(dto, article);
        article.setIsDeleted(0);
        newsArticleMapper.insert(article);

        NewsHotMetrics metrics = new NewsHotMetrics();
        metrics.setNewsId(article.getId());
        int hotValue = dto.getHotValue() != null ? dto.getHotValue() : 0;
        metrics.setHotValue(hotValue);
        metrics.setHotScore((double) hotValue);
        metrics.setViewCount(0);
        metrics.setHotTrend(0);
        newsHotMetricsMapper.insert(metrics);

        // 保存成功后，记录到Redis去重集合
        markDedupInRedis(dto.getTitle(), dto.getSourcePlatform());

        log.info("【新增】创建新闻文章成功, id: {}, title={}, platform={}, uniqueKey: {}",
            article.getId(), dto.getTitle(), dto.getSourcePlatform(), dto.getUniqueKey());

        clearNewsCache();
        return article;
    }

    /**
     * Redis SET 快速去重检查
     */
    private boolean isDuplicateByRedis(String title, String platform) {
        if (title == null || platform == null) return false;
        try {
            String dedupKey = DEDUP_SET_PREFIX + platform;
            Boolean isMember = redisTemplate.opsForSet().isMember(dedupKey, title);
            return Boolean.TRUE.equals(isMember);
        } catch (Exception e) {
            log.debug("Redis去重检查失败，降级到DB: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 将标题标记到Redis去重集合（7天过期）
     */
    private void markDedupInRedis(String title, String platform) {
        if (title == null || platform == null) return;
        try {
            String dedupKey = DEDUP_SET_PREFIX + platform;
            redisTemplate.opsForSet().add(dedupKey, title);
            redisTemplate.expire(dedupKey, 7, TimeUnit.DAYS);
        } catch (Exception e) {
            log.debug("Redis去重标记失败: {}", e.getMessage());
        }
    }

    private NewsArticle findExactDuplicate(String title, String platform) {
        if (title == null || title.isEmpty() || platform == null || platform.isEmpty()) {
            return null;
        }

        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        Page<NewsArticle> pageParam = new Page<>(1, 100);
        IPage<NewsArticle> recentArticles = newsArticleMapper.selectPageWithCategory(
                pageParam, null, null, platform, sevenDaysAgo, null);

        for (NewsArticle article : recentArticles.getRecords()) {
            if (title.equals(article.getTitle())) {
                return article;
            }
        }

        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public IPage<NewsArticleListVO> listArticles(Integer categoryId, String keyword,
                                                  String sourcePlatform,
                                                  LocalDateTime startTime, LocalDateTime endTime,
                                                  Integer page, Integer size) {
        String cacheKey = buildListCacheKey(categoryId, keyword, sourcePlatform, startTime, endTime, page, size);

        try {
            Object cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                log.debug("命中Redis缓存: {}", cacheKey);
                return (IPage<NewsArticleListVO>) cached;
            }
        } catch (Exception e) {
            log.warn("读取Redis缓存失败: {}", e.getMessage());
        }

        Page<NewsArticle> pageParam = new Page<>(page, size);
        IPage<NewsArticle> articlePage = newsArticleMapper.selectPageWithCategory(
                pageParam, categoryId, keyword, sourcePlatform, startTime, endTime);

        IPage<NewsArticleListVO> voPage = articlePage.convert(this::convertToListVO);

        try {
            long ttl = (keyword != null && !keyword.isEmpty()) ? 3 : 5;
            redisTemplate.opsForValue().set(cacheKey, voPage, ttl, TimeUnit.MINUTES);
            log.debug("写入Redis缓存: {}, TTL={}min", cacheKey, ttl);
        } catch (Exception e) {
            log.warn("写入Redis缓存失败: {}", e.getMessage());
        }

        return voPage;
    }

    @Override
    public NewsArticleDetailVO getArticleDetail(Long id) {
        NewsArticle article = newsArticleMapper.selectById(id);
        if (article == null) {
            throw new RuntimeException("新闻不存在");
        }

        NewsCategory category = null;
        if (article.getCategoryId() != null) {
            category = newsCategoryMapper.selectById(article.getCategoryId());
        }

        NewsHotMetrics metrics = newsHotMetricsMapper.selectById(id);

        NewsArticleDetailVO vo = new NewsArticleDetailVO();
        BeanUtils.copyProperties(article, vo);

        if (category != null) {
            NewsArticleDetailVO.CategoryInfo categoryInfo = new NewsArticleDetailVO.CategoryInfo();
            categoryInfo.setId(category.getId());
            categoryInfo.setName(category.getName());
            vo.setCategory(categoryInfo);
        }

        if (metrics != null) {
            NewsArticleDetailVO.HotMetricsInfo hotMetricsInfo = new NewsArticleDetailVO.HotMetricsInfo();
            BeanUtils.copyProperties(metrics, hotMetricsInfo);
            vo.setHotMetrics(hotMetricsInfo);
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteArticle(Long id) {
        NewsArticle article = newsArticleMapper.selectById(id);
        if (article == null) {
            throw new RuntimeException("新闻不存在");
        }

        article.setIsDeleted(1);
        int result = newsArticleMapper.updateById(article);

        log.info("删除新闻文章成功, id: {}", id);
        clearNewsCache();
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementViewCount(Long newsId) {
        newsArticleMapper.incrementViewCount(newsId);
        newsHotMetricsMapper.incrementViewCount(newsId);
        log.debug("增加新闻阅读量, newsId: {}", newsId);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<NewsHotRankingVO> getHotRanking(Integer limit) {
        String cacheKey = CACHE_HOT_RANKING + limit;

        try {
            Object cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                log.debug("命中Redis热门排行缓存");
                return (List<NewsHotRankingVO>) cached;
            }
        } catch (Exception e) {
            log.warn("读取Redis缓存失败: {}", e.getMessage());
        }

        List<NewsHotMetrics> metricsList = newsHotMetricsMapper.selectHotRanking(limit);

        List<NewsHotRankingVO> rankingList = new ArrayList<>();
        for (int i = 0; i < metricsList.size(); i++) {
            NewsHotMetrics metrics = metricsList.get(i);
            NewsArticle article = newsArticleMapper.selectById(metrics.getNewsId());

            if (article != null) {
                NewsHotRankingVO vo = new NewsHotRankingVO();
                vo.setNewsId(metrics.getNewsId());
                vo.setTitle(article.getTitle());
                vo.setCoverImage(article.getCoverImage());
                vo.setSourcePlatform(article.getSourcePlatform());
                vo.setHotScore(metrics.getHotScore());
                vo.setHotValue(metrics.getHotValue());
                vo.setViewCount(metrics.getViewCount());
                vo.setHotTrend(metrics.getHotTrend());
                vo.setRank(i + 1);

                if (article.getCategoryId() != null) {
                    NewsCategory category = newsCategoryMapper.selectById(article.getCategoryId());
                    if (category != null) {
                        vo.setCategoryName(category.getName());
                    }
                }

                rankingList.add(vo);
            }
        }

        try {
            redisTemplate.opsForValue().set(cacheKey, rankingList, 5, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("写入Redis缓存失败: {}", e.getMessage());
        }

        return rankingList;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<NewsArticleListVO> getLatestNews(Integer limit) {
        String cacheKey = CACHE_LATEST + limit;

        try {
            Object cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                log.debug("命中Redis最新新闻缓存");
                return (List<NewsArticleListVO>) cached;
            }
        } catch (Exception e) {
            log.warn("读取Redis缓存失败: {}", e.getMessage());
        }

        LocalDateTime oneWeekAgo = LocalDateTime.now().minusWeeks(1);

        Page<NewsArticle> pageParam = new Page<>(1, limit);
        IPage<NewsArticle> articlePage = newsArticleMapper.selectPageWithCategory(
                pageParam, null, null, null, oneWeekAgo, null);

        List<NewsArticleListVO> result = articlePage.getRecords().stream()
                .map(this::convertToListVO)
                .collect(Collectors.toList());

        try {
            redisTemplate.opsForValue().set(cacheKey, result, 3, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("写入Redis缓存失败: {}", e.getMessage());
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateHotMetrics() {
        log.info("批量更新热度指标完成");
        clearNewsCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cleanupOldData() {
        try {
            long totalCount = newsArticleMapper.selectCount(null);

            if (totalCount <= 500) {
                log.info("当前新闻数量: {}，无需清理", totalCount);
                return;
            }

            long deleteCount = totalCount - 500;

            // 直接按发布时间升序查最旧的记录（不走去重查询）
            LambdaQueryWrapper<NewsArticle> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByAsc(NewsArticle::getPublishTime);
            wrapper.last("LIMIT " + deleteCount);

            List<NewsArticle> oldArticles = newsArticleMapper.selectList(wrapper);

            List<Long> idsToDelete = oldArticles.stream()
                    .map(NewsArticle::getId)
                    .collect(Collectors.toList());

            if (!idsToDelete.isEmpty()) {
                for (Long id : idsToDelete) {
                    newsHotMetricsMapper.deleteById(id);
                }

                for (Long id : idsToDelete) {
                    newsArticleMapper.deleteById(id);
                }

                log.info("清理旧数据完成: 删除{}条，剩余500条", deleteCount);
                clearNewsCache();
            }
        } catch (Exception e) {
            log.error("清理旧数据失败", e);
        }
    }

    private void clearNewsCache() {
        try {
            Set<String> listKeys = redisTemplate.keys(CACHE_LIST_PREFIX + "*");
            Set<String> hotKeys = redisTemplate.keys(CACHE_HOT_RANKING + "*");
            Set<String> latestKeys = redisTemplate.keys(CACHE_LATEST + "*");

            int count = 0;
            if (listKeys != null && !listKeys.isEmpty()) {
                redisTemplate.delete(listKeys);
                count += listKeys.size();
            }
            if (hotKeys != null && !hotKeys.isEmpty()) {
                redisTemplate.delete(hotKeys);
                count += hotKeys.size();
            }
            if (latestKeys != null && !latestKeys.isEmpty()) {
                redisTemplate.delete(latestKeys);
                count += latestKeys.size();
            }

            if (count > 0) {
                log.info("清除新闻Redis缓存: {}个key", count);
            }
        } catch (Exception e) {
            log.warn("清除Redis缓存失败: {}", e.getMessage());
        }
    }

    private String buildListCacheKey(Integer categoryId, String keyword, String sourcePlatform,
                                     LocalDateTime startTime, LocalDateTime endTime,
                                     Integer page, Integer size) {
        StringBuilder sb = new StringBuilder(CACHE_LIST_PREFIX);
        sb.append("c").append(categoryId != null ? categoryId : "0");
        sb.append(":k").append(keyword != null ? keyword.hashCode() : "0");
        sb.append(":p").append(sourcePlatform != null ? sourcePlatform.hashCode() : "0");
        sb.append(":s").append(startTime != null ? startTime.hashCode() : "0");
        sb.append(":e").append(endTime != null ? endTime.hashCode() : "0");
        sb.append(":pg").append(page).append(":sz").append(size);
        return sb.toString();
    }

    private NewsArticleListVO convertToListVO(NewsArticle article) {
        NewsArticleListVO vo = new NewsArticleListVO();
        vo.setId(article.getId());
        vo.setTitle(article.getTitle());
        vo.setSummary(article.getSummary());
        vo.setContentUrl(article.getContentUrl());
        vo.setCoverImage(article.getCoverImage());
        vo.setSourcePlatform(article.getSourcePlatform());
        vo.setAuthor(article.getAuthor());
        vo.setPublishTime(article.getPublishTime());

        if (article.getCategoryId() != null) {
            NewsCategory category = newsCategoryMapper.selectById(article.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }

        NewsHotMetrics metrics = newsHotMetricsMapper.selectById(article.getId());
        if (metrics != null) {
            vo.setViewCount(metrics.getViewCount());
            vo.setHotScore(metrics.getHotScore());
            vo.setHotTrend(metrics.getHotTrend());
        }

        return vo;
    }
}