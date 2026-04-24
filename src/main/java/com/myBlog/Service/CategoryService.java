package com.myBlog.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.myBlog.Dao.Category;
import com.myBlog.Dto.CategoryDTO;

import java.util.List;

public interface CategoryService extends IService<Category> {

    /**
     * 创建分类
     */
    Category createCategory(CategoryDTO dto);

    /**
     * 更新分类
     */
    Category updateCategory(CategoryDTO dto);

    /**
     * 删除分类
     */
    void deleteCategory(Integer id);

    /**
     * 获取所有分类（树形结构）
     */
    List<Category> getCategoryTree();

    /**
     * 获取分类列表
     */
    List<Category> listCategories();

    /**
     * 根据ID获取分类
     */
    Category getCategoryById(Integer id);

    /**
     * 更新分类文章数量
     */
    void updatePostCount(Integer categoryId);

    /**
     * 根据文章ID获取分类列表
     */
    List<Category> getCategoriesByPostId(Integer postId);
}
