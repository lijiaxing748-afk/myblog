package com.myBlog.Controller;

import com.myBlog.Dao.Category;
import com.myBlog.Dto.CategoryDTO;
import com.myBlog.Service.CategoryService;
import com.myBlog.Vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 获取所有分类
     */
    @GetMapping
    public Result listCategories() {
        List<Category> categories = categoryService.listCategories();
        return Result.success(categories);
    }

    /**
     * 获取分类树
     */
    @GetMapping("/tree")
    public Result getCategoryTree() {
        List<Category> tree = categoryService.getCategoryTree();
        return Result.success(tree);
    }

    /**
     * 根据ID获取分类
     */
    @GetMapping("/{id}")
    public Result getCategoryById(@PathVariable Integer id) {
        Category category = categoryService.getCategoryById(id);
        if (category == null) {
            return Result.fail("分类不存在");
        }
        return Result.success(category);
    }

    /**
     * 创建分类
     */
    @PostMapping
    public Result createCategory(@RequestBody CategoryDTO dto) {
        try {
            Category category = categoryService.createCategory(dto);
            return Result.success(category);
        } catch (Exception e) {
            return Result.fail("创建分类失败: " + e.getMessage());
        }
    }

    /**
     * 更新分类
     */
    @PutMapping("/{id}")
    public Result updateCategory(@PathVariable Integer id, @RequestBody CategoryDTO dto) {
        try {
            dto.setId(id);
            Category category = categoryService.updateCategory(dto);
            return Result.success(category);
        } catch (Exception e) {
            return Result.fail("更新分类失败: " + e.getMessage());
        }
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    public Result deleteCategory(@PathVariable Integer id) {
        try {
            categoryService.deleteCategory(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.fail("删除分类失败: " + e.getMessage());
        }
    }
}
