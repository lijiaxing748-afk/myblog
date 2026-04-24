package com.myBlog.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.myBlog.Dao.Tag;
import com.myBlog.Dto.TagDTO;

import java.util.List;

public interface TagService extends IService<Tag> {

    /**
     * 创建标签
     */
    Tag createTag(TagDTO dto);

    /**
     * 更新标签
     */
    Tag updateTag(TagDTO dto);

    /**
     * 删除标签
     */
    void deleteTag(Integer id);

    /**
     * 获取所有标签
     */
    List<Tag> listTags();

    /**
     * 获取热门标签
     */
    List<Tag> getHotTags(Integer limit);

    /**
     * 根据名称获取或创建标签
     */
    Tag getOrCreateTag(String tagName);

    /**
     * 更新标签文章数量
     */
    void updatePostCount(Integer tagId);

    /**
     * 根据文章ID获取标签列表
     */
    List<Tag> getTagsByPostId(Integer postId);
}
