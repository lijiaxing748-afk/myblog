package com.myBlog.Service.ServiceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.myBlog.Dao.NewsCategory;
import com.myBlog.Mapper.NewsCategoryMapper;
import com.myBlog.Service.NewsCategoryService;
import com.myBlog.Vo.NewsCategoryVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 新闻分类服务实现类
 */
@Service
@Slf4j
public class NewsCategoryServiceImpl implements NewsCategoryService {
    
    @Autowired
    private NewsCategoryMapper newsCategoryMapper;
    
    @Override
    public List<NewsCategoryVO> getAllCategories() {
        List<NewsCategory> categories = newsCategoryMapper.selectAllOrderBySort();
        return categories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public NewsCategoryVO getCategoryById(Integer id) {
        NewsCategory category = newsCategoryMapper.selectById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        return convertToVO(category);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public NewsCategory createCategory(String name, Integer sortOrder) {
        // 检查分类名是否已存在
        LambdaQueryWrapper<NewsCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NewsCategory::getName, name);
        Long count = newsCategoryMapper.selectCount(wrapper);
        if (count > 0) {
            throw new RuntimeException("分类名称已存在");
        }
        
        NewsCategory category = new NewsCategory();
        category.setName(name);
        category.setSortOrder(sortOrder != null ? sortOrder : 0);
        newsCategoryMapper.insert(category);
        
        log.info("创建新闻分类成功, name: {}", name);
        return category;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCategory(Integer id, String name, Integer sortOrder) {
        NewsCategory category = newsCategoryMapper.selectById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        
        category.setName(name);
        category.setSortOrder(sortOrder);
        int result = newsCategoryMapper.updateById(category);
        
        log.info("更新新闻分类成功, id: {}", id);
        return result > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCategory(Integer id) {
        NewsCategory category = newsCategoryMapper.selectById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        
        // TODO: 检查是否有文章使用该分类
        
        int result = newsCategoryMapper.deleteById(id);
        log.info("删除新闻分类成功, id: {}", id);
        return result > 0;
    }
    
    /**
     * 转换为VO
     */
    private NewsCategoryVO convertToVO(NewsCategory category) {
        NewsCategoryVO vo = new NewsCategoryVO();
        BeanUtils.copyProperties(category, vo);
        return vo;
    }
}
