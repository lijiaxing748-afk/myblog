package com.myBlog.Vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 热门新闻排行榜VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewsHotRankingVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 新闻ID
     */
    private Long newsId;
    
    /**
     * 新闻标题
     */
    private String title;
    
    /**
     * 封面图URL
     */
    private String coverImage;
    
    /**
     * 分类名称
     */
    private String categoryName;
    
    /**
     * 来源平台
     */
    private String sourcePlatform;
    
    /**
     * 热度得分
     */
    private Double hotScore;
    
    /**
     * 原始热度值
     */
    private Integer hotValue;
    
    /**
     * 阅读量
     */
    private Integer viewCount;
    
    /**
     * 热度趋势(1:上升, 0:持平, -1:下降)
     */
    private Integer hotTrend;
    
    /**
     * 排名
     */
    private Integer rank;
}
