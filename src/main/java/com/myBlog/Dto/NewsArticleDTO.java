package com.myBlog.Dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 新闻文章创建/更新DTO
 */
@Data
public class NewsArticleDTO {
    
    /**
     * 第三方平台唯一标识(用于去重)
     */
    private String uniqueKey;
    
    /**
     * 新闻标题
     */
    private String title;
    
    /**
     * 摘要/简述
     */
    private String summary;
    
    /**
     * 新闻正文内容
     */
    private String content;
    
    /**
     * 原文跳转链接
     */
    private String contentUrl;
    
    /**
     * 封面图URL
     */
    private String coverImage;
    
    /**
     * 关联分类ID
     */
    private Integer categoryId;
    
    /**
     * 来源(微博, 知乎, 澎湃等)
     */
    private String sourcePlatform;
    
    /**
     * 作者/发布者
     */
    private String author;
    
    /**
     * 原文发布时间
     */
    private LocalDateTime publishTime;
    
    /**
     * 原始热度数值
     */
    private Integer hotValue;
}
