package com.myBlog.Dto;

import lombok.Data;
import java.util.List;

@Data
public class PostUpdateDTO {
    private Integer id;
    private String title;
    private String markdownContent;
    private String summary;
    private String coverImg;
    private String bannerImg;
    private List<Integer> categoryIds;
    private List<String> tagNames;
    private String status;
    private String changeSummary; // 修改说明
}
