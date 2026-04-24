package com.myBlog.Service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.myBlog.Dao.NewsArticle;
import com.myBlog.Dto.NewsArticleDTO;
import com.myBlog.Vo.NewsArticleDetailVO;
import com.myBlog.Vo.NewsArticleListVO;
import com.myBlog.Vo.NewsHotRankingVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 新闻文章服务接口
 */
public interface NewsArticleService {
    
    /**
     * 保存或更新新闻(根据uniqueKey去重)
     */
    NewsArticle saveOrUpdateArticle(NewsArticleDTO dto);
    
    /**
     * 分页查询新闻列表
     */
    IPage<NewsArticleListVO> listArticles(Integer categoryId, String keyword, 
                                          String sourcePlatform, 
                                          LocalDateTime startTime, LocalDateTime endTime,
                                          Integer page, Integer size);
    
    /**
     * 获取新闻详情
     */
    NewsArticleDetailVO getArticleDetail(Long id);
    
    /**
     * 删除新闻(逻辑删除)
     */
    boolean deleteArticle(Long id);
    
    /**
     * 增加阅读量
     */
    void incrementViewCount(Long newsId);
    
    /**
     * 获取热门新闻排行榜
     */
    List<NewsHotRankingVO> getHotRanking(Integer limit);
    
    /**
     * 获取最新新闻
     */
    List<NewsArticleListVO> getLatestNews(Integer limit);
    
    /**
     * 批量更新热度指标
     */
    void batchUpdateHotMetrics();
    
    /**
     * 清理旧数据，保持数据库最多500条记录
     */
    void cleanupOldData();
}
