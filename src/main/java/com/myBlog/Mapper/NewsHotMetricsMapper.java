package com.myBlog.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myBlog.Dao.NewsHotMetrics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 新闻热度动态表Mapper接口
 */
@Mapper
public interface NewsHotMetricsMapper extends BaseMapper<NewsHotMetrics> {
    
    /**
     * 查询热门新闻排行榜(按热度得分降序)
     */
    List<NewsHotMetrics> selectHotRanking(@Param("limit") Integer limit);
    
    /**
     * 批量更新热度趋势
     */
    int batchUpdateHotTrend(@Param("metricsList") List<NewsHotMetrics> metricsList);
    
    /**
     * 增加阅读量
     */
    int incrementViewCount(@Param("newsId") Long newsId);
}
