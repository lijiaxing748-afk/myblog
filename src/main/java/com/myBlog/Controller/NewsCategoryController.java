package com.myBlog.Controller;

import com.myBlog.Dao.NewsCategory;
import com.myBlog.Service.NewsCategoryService;
import com.myBlog.Vo.NewsCategoryVO;
import com.myBlog.Vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 新闻分类控制器
 */
@RestController
@RequestMapping("/api/news/category")
@Tag(name = "新闻分类管理", description = "新闻分类的增删改查接口")
@Slf4j
public class NewsCategoryController {
    
    @Autowired
    private NewsCategoryService newsCategoryService;
    
    /**
     * 获取所有分类
     */
    @GetMapping("/list")
    @Operation(summary = "获取所有分类", description = "按排序权重降序返回")
    public Result<List<NewsCategoryVO>> getAllCategories() {
        try {
            List<NewsCategoryVO> categories = newsCategoryService.getAllCategories();
            return Result.success(categories);
        } catch (Exception e) {
            log.error("获取分类列表失败", e);
            return Result.fail("获取失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取分类
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取分类", description = "获取单个分类详情")
    public Result<NewsCategoryVO> getCategoryById(@PathVariable Integer id) {
        try {
            NewsCategoryVO category = newsCategoryService.getCategoryById(id);
            return Result.success(category);
        } catch (Exception e) {
            log.error("获取分类详情失败, id: {}", id, e);
            return Result.fail("获取失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建分类
     */
    @PostMapping
    @Operation(summary = "创建分类", description = "创建新的新闻分类")
    public Result<NewsCategory> createCategory(
            @Parameter(description = "分类名称") @RequestParam String name,
            @Parameter(description = "排序权重") @RequestParam(required = false) Integer sortOrder) {
        try {
            if (name == null || name.isEmpty()) {
                return Result.fail("分类名称不能为空");
            }
            
            NewsCategory category = newsCategoryService.createCategory(name, sortOrder);
            return Result.success(category);
        } catch (Exception e) {
            log.error("创建分类失败", e);
            return Result.fail("创建失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新分类
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新分类", description = "更新分类信息")
    public Result<String> updateCategory(
            @PathVariable Integer id,
            @Parameter(description = "分类名称") @RequestParam String name,
            @Parameter(description = "排序权重") @RequestParam(required = false) Integer sortOrder) {
        try {
            if (name == null || name.isEmpty()) {
                return Result.fail("分类名称不能为空");
            }
            
            boolean success = newsCategoryService.updateCategory(id, name, sortOrder);
            if (success) {
                return Result.success("更新成功");
            } else {
                return Result.fail("更新失败");
            }
        } catch (Exception e) {
            log.error("更新分类失败, id: {}", id, e);
            return Result.fail("更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除分类", description = "删除指定分类")
    public Result<String> deleteCategory(@PathVariable Integer id) {
        try {
            boolean success = newsCategoryService.deleteCategory(id);
            if (success) {
                return Result.success("删除成功");
            } else {
                return Result.fail("删除失败");
            }
        } catch (Exception e) {
            log.error("删除分类失败, id: {}", id, e);
            return Result.fail("删除失败: " + e.getMessage());
        }
    }
}
