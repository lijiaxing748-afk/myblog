package com.myBlog.Service.ServiceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.myBlog.Dao.Category;
import com.myBlog.Dao.PostCategory;
import com.myBlog.Dto.CategoryDTO;
import com.myBlog.Mapper.CategoryMapper;
import com.myBlog.Mapper.PostCategoryMapper;
import com.myBlog.Service.CategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Autowired
    private PostCategoryMapper postCategoryMapper;
    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    @Transactional
    public Category createCategory(CategoryDTO dto) {
        Category category = new Category();
        BeanUtils.copyProperties(dto, category);
        category.setPostCount(0);
        save(category);
        return category;
    }

    @Override
    @Transactional
    public Category updateCategory(CategoryDTO dto) {
        Category category = getById(dto.getId());
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        BeanUtils.copyProperties(dto, category);
        updateById(category);
        return category;
    }

    @Override
    @Transactional
    public void deleteCategory(Integer id) {
        removeById(id);
    }

    @Override
    public List<Category> getCategoryTree() {
        List<Category> allCategories = list();
        return allCategories.stream()
                .filter(c -> c.getParentId() == null)
                .collect(Collectors.toList());
    }

    @Override
    public List<Category> listCategories() {
        return list(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getSortOrder)
                .orderByDesc(Category::getCreatedAt));
    }

    @Override
    public Category getCategoryById(Integer id) {
        return getById(id);
    }

    @Override
    @Transactional
    public void updatePostCount(Integer categoryId) {
        Category category = getById(categoryId);
        if (category != null) {
            LambdaQueryWrapper<PostCategory> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PostCategory::getCategoryId, categoryId);
            long count = postCategoryMapper.selectCount(wrapper);
            category.setPostCount((int) count);
            updateById(category);
        }
    }

    @Override
    public List<Category> getCategoriesByPostId(Integer postId) {
        LambdaQueryWrapper<PostCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostCategory::getPostId, postId.longValue());
        List<PostCategory> postCategories = postCategoryMapper.selectList(wrapper);

        return postCategories.stream()
                .map(pc -> categoryMapper.selectById(pc.getCategoryId()))
                .filter(c -> c != null)
                .collect(Collectors.toList());
    }
}
