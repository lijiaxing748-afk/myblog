package com.myBlog.Dto;

import lombok.Data;

@Data
public class CategoryDTO {
    private Integer id;
    private String name;
    private String slug;
    private String description;
    private Integer parentId;
    private Integer sortOrder;
}
