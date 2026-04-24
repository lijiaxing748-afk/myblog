package com.myBlog.Vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 新闻分类VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewsCategoryVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 分类ID
     */
    private Integer id;
    
    /**
     * 分类名称
     */
    private String name;
    
    /**
     * 排序权重
     */
    private Integer sortOrder;
}
