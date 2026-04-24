package com.myBlog.Dao;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 新闻主表实体类 - 存储静态内容
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("news_article")
public class NewsArticle implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 第三方平台唯一标识(用于去重)
     */
    @TableField("unique_key")
    private String uniqueKey;
    
    /**
     * 新闻标题
     */
    @TableField("title")
    private String title;
    
    /**
     * 摘要/简述
     */
    @TableField("summary")
    private String summary;
    
    /**
     * 新闻正文内容
     */
    @TableField("content")
    private String content;
    
    /**
     * 原文跳转链接
     */
    @TableField("content_url")
    private String contentUrl;
    
    /**
     * 封面图URL
     */
    @TableField("cover_image")
    private String coverImage;
    
    /**
     * 关联分类ID
     */
    @TableField("category_id")
    private Integer categoryId;
    
    /**
     * 来源(微博, 知乎, 澎湃等)
     */
    @TableField("source_platform")
    private String sourcePlatform;
    
    /**
     * 作者/发布者
     */
    @TableField("author")
    private String author;
    
    /**
     * 原文发布时间
     */
    @TableField("publish_time")
    private LocalDateTime publishTime;
    
    /**
     * 入库时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 逻辑删除(0:正常, 1:删除)
     */
    @TableField("is_deleted")
    @TableLogic
    private Integer isDeleted;
    
    /**
     * 关联数据（不映射到数据库）
     */
    @TableField(exist = false)
    private NewsCategory category;
    
    @TableField(exist = false)
    private NewsHotMetrics hotMetrics;
}
