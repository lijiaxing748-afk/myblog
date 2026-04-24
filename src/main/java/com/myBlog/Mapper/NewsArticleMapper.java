package com.myBlog.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.myBlog.Dao.NewsArticle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 新闻主表Mapper接口
 */
@Mapper
public interface NewsArticleMapper extends BaseMapper<NewsArticle> {
    
    /**
     * 分页查询新闻列表(带分类信息)
     */
    IPage<NewsArticle> selectPageWithCategory(Page<NewsArticle> page, 
                                               @Param("categoryId") Integer categoryId,
                                               @Param("keyword") String keyword,
                                               @Param("sourcePlatform") String sourcePlatform,
                                               @Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根据唯一键查询新闻
     */
    NewsArticle selectByUniqueKey(@Param("uniqueKey") String uniqueKey);
    
    /**
     * 查询热门新闻(按发布时间降序)
     */
    List<NewsArticle> selectHotNews(@Param("limit") Integer limit);
    
    /**
     * 增加文章阅读量
     */
    int incrementViewCount(@Param("newsId") Long newsId);
}
