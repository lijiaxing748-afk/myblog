package com.myBlog.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myBlog.Dao.NewsCategory;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 新闻分类Mapper接口
 */
@Mapper
public interface NewsCategoryMapper extends BaseMapper<NewsCategory> {
    
    /**
     * 查询所有分类(按排序权重降序)
     */
    List<NewsCategory> selectAllOrderBySort();
}
