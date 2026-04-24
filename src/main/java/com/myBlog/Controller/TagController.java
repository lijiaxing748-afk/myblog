package com.myBlog.Controller;

import com.myBlog.Dao.Tag;
import com.myBlog.Dto.TagDTO;
import com.myBlog.Service.TagService;
import com.myBlog.Vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    @Autowired
    private TagService tagService;

    /**
     * 获取所有标签
     */
    @GetMapping
    public Result listTags() {
        List<Tag> tags = tagService.listTags();
        return Result.success(tags);
    }

    /**
     * 获取热门标签
     */
    @GetMapping("/hot")
    public Result getHotTags(@RequestParam(defaultValue = "10") Integer limit) {
        List<Tag> hotTags = tagService.getHotTags(limit);
        return Result.success(hotTags);
    }

    /**
     * 根据ID获取标签
     */
    @GetMapping("/{id}")
    public Result getTagById(@PathVariable Integer id) {
        Tag tag = tagService.getById(id);
        if (tag == null) {
            return Result.fail("标签不存在");
        }
        return Result.success(tag);
    }

    /**
     * 创建标签
     */
    @PostMapping
    public Result createTag(@RequestBody TagDTO dto) {
        try {
            Tag tag = tagService.createTag(dto);
            return Result.success(tag);
        } catch (Exception e) {
            return Result.fail("创建标签失败: " + e.getMessage());
        }
    }

    /**
     * 更新标签
     */
    @PutMapping("/{id}")
    public Result updateTag(@PathVariable Integer id, @RequestBody TagDTO dto) {
        try {
            dto.setId(id);
            Tag tag = tagService.updateTag(dto);
            return Result.success(tag);
        } catch (Exception e) {
            return Result.fail("更新标签失败: " + e.getMessage());
        }
    }

    /**
     * 删除标签
     */
    @DeleteMapping("/{id}")
    public Result deleteTag(@PathVariable Integer id) {
        try {
            tagService.deleteTag(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.fail("删除标签失败: " + e.getMessage());
        }
    }
}
