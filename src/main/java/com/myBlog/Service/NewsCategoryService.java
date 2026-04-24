package com.myBlog.Service;

import com.myBlog.Dao.NewsCategory;
import com.myBlog.Vo.NewsCategoryVO;

import java.util.List;

/**
 * 新闻分类服务接口
 */
public interface NewsCategoryService {
    
    /**
     * 获取所有分类(按排序权重降序)
     */
    List<NewsCategoryVO> getAllCategories();
    
    /**
     * 根据ID获取分类
     */
    NewsCategoryVO getCategoryById(Integer id);
    
    /**
     * 创建分类
     */
    NewsCategory createCategory(String name, Integer sortOrder);
    
    /**
     * 更新分类
     */
    boolean updateCategory(Integer id, String name, Integer sortOrder);
    
    /**
     * 删除分类
     */
    boolean deleteCategory(Integer id);
}
