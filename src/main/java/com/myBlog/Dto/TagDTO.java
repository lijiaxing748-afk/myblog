package com.myBlog.Dto;

import lombok.Data;

@Data
public class TagDTO {
    private Integer id;
    private String name;
    private String slug;
    private String color;
}
