package com.myBlog.Vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 新闻文章列表VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewsArticleListVO implements Serializable {
    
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
     * 分类名称
     */
    private String categoryName;
    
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
     * 阅读量
     */
    private Integer viewCount;
    
    /**
     * 热度得分
     */
    private Double hotScore;
    
    /**
     * 热度趋势(1:上升, 0:持平, -1:下降)
     */
    private Integer hotTrend;
}
