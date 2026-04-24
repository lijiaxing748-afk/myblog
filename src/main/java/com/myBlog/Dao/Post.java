package com.myBlog.Dao;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("post")
public class Post implements Serializable {
    @TableId(type = IdType.AUTO)
    private Integer id;  // 注意：数据库实际是INT，如果需要改为BIGINT请修改数据库

    @TableField("title")
    private String title;

    @TableField(value = "content", insertStrategy = FieldStrategy.NOT_NULL, updateStrategy = FieldStrategy.NOT_NULL)
    private String content;

    @TableField(value = "author", insertStrategy = FieldStrategy.NOT_NULL, updateStrategy = FieldStrategy.NOT_NULL)
    private String author;  // 作者名称（用于显示）

    @TableField("author_id")
    private Long authorId;  // 关联 user 表的 id（用于权限控制）

    @TableField("summary")
    private String summary;  // 文章摘要

    @TableField(value = "cover_img", insertStrategy = FieldStrategy.ALWAYS, updateStrategy = FieldStrategy.ALWAYS)
    private String coverImg;  // 封面图片URL

    @TableField(value = "banner_img", insertStrategy = FieldStrategy.ALWAYS, updateStrategy = FieldStrategy.ALWAYS)
    private String bannerImg;  // 头图URL

    @TableField("status")
    private String status;  // 文章状态: draft, published, archived

    @TableField("view_count")
    private Integer viewCount;  // 浏览量

    @TableField("like_count")
    private Integer likeCount;  // 点赞数

    @TableField("comment_count")
    private Integer commentCount;  // 评论数

    @TableField("is_top")
    private Boolean isTop;  // 是否置顶

    @TableField("publish_time")
    private LocalDateTime publishTime;  // 发布时间

    @TableField("markdown_content")
    private String markdownContent;  // 原始Markdown内容

    @TableField("html_content")
    private String htmlContent;  // 渲染后的HTML内容

    @TableField("reading_time")
    private Integer readingTime;  // 预计阅读时长(分钟)

    @TableField("word_count")
    private Integer wordCount;  // 字数统计

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.UPDATE)
    private LocalDateTime updatedAt;

    // 关联数据（不映射到数据库）
    @TableField(exist = false)
    private List<Category> categories;

    @TableField(exist = false)
    private List<Tag> tags;
}
