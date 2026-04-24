package com.myBlog.Vo;

import com.myBlog.Dao.Category;
import com.myBlog.Dao.Tag;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostDetailVO {
    private Integer id;
    private String title;
    private String content;
    private String markdownContent;
    private String htmlContent;
    private String author;
    private Integer authorId;
    private String summary;
    private String coverImg;
    private String bannerImg;
    private String status;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Boolean isTop;
    private Integer readingTime;
    private Integer wordCount;
    private LocalDateTime publishTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<Category> categories;
    private List<Tag> tags;
}
