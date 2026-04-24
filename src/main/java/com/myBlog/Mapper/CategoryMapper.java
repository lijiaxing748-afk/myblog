package com.myBlog.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myBlog.Dao.Category;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
