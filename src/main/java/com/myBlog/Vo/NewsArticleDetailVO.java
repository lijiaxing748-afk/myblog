package com.myBlog.Vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 新闻文章详情VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewsArticleDetailVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 新闻标题
     */
    private String title;
    
    /**
     * 摘要/简述
     */
    private String summary;
    
    /**
     * 原文跳转链接
     */
    private String contentUrl;
    
    /**
     * 封面图URL
     */
    private String coverImage;
    
    /**
     * 分类信息
     */
    private CategoryInfo category;
    
    /**
     * 来源平台
     */
    private String sourcePlatform;
    
    /**
     * 作者
     */
    private String author;
    
    /**
     * 发布时间
     */
    private LocalDateTime publishTime;
    
    /**
     * 入库时间
     */
    private LocalDateTime createTime;
    
    /**
     * 热度指标
     */
    private HotMetricsInfo hotMetrics;
    
    /**
     * 分类信息内部类
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryInfo implements Serializable {
        private Integer id;
        private String name;
    }
    
    /**
     * 热度指标内部类
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HotMetricsInfo implements Serializable {
        private Integer hotValue;
        private Double hotScore;
        private Integer viewCount;
        private Integer hotTrend;
        private LocalDateTime updateTime;
    }
}
