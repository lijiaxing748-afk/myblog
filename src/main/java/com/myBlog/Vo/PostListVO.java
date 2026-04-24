package com.myBlog.Vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostListVO {
    private Integer id;
    private String title;
    private String summary;
    private String coverImg;
    private String author;
    private String status;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Boolean isTop;
    private Integer readingTime;
    private LocalDateTime publishTime;
    private LocalDateTime createdAt;
    private List<String> categoryNames;
    private List<String> tagNames;
}
