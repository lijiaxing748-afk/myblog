package com.myBlog.Service.ServiceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.myBlog.Dao.PostTag;
import com.myBlog.Dao.Tag;
import com.myBlog.Dto.TagDTO;
import com.myBlog.Mapper.PostTagMapper;
import com.myBlog.Mapper.TagMapper;
import com.myBlog.Service.TagService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {

    @Autowired
    private PostTagMapper postTagMapper;
    @Autowired
    private TagMapper tagMapper;

    @Override
    @Transactional
    public Tag createTag(TagDTO dto) {
        Tag tag = new Tag();
        BeanUtils.copyProperties(dto, tag);
        tag.setPostCount(0);
        save(tag);
        return tag;
    }

    @Override
    @Transactional
    public Tag updateTag(TagDTO dto) {
        Tag tag = getById(dto.getId());
        if (tag == null) {
            throw new RuntimeException("标签不存在");
        }
        BeanUtils.copyProperties(dto, tag);
        updateById(tag);
        return tag;
    }

    @Override
    @Transactional
    public void deleteTag(Integer id) {
        removeById(id);
    }

    @Override
    public List<Tag> listTags() {
        return list(new LambdaQueryWrapper<Tag>()
                .orderByDesc(Tag::getPostCount));
    }

    @Override
    public List<Tag> getHotTags(Integer limit) {
        return list(new LambdaQueryWrapper<Tag>()
                .orderByDesc(Tag::getPostCount)
                .last("LIMIT " + limit));
    }

    @Override
    @Transactional
    public Tag getOrCreateTag(String tagName) {
        Tag tag = getOne(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getName, tagName));

        if (tag == null) {
            tag = new Tag();
            tag.setName(tagName);
            tag.setSlug(tagName.toLowerCase().replaceAll("\\s+", "-"));
            tag.setPostCount(0);
            save(tag);
        }
        return tag;
    }

    @Override
    @Transactional
    public void updatePostCount(Integer tagId) {
        Tag tag = getById(tagId);
        if (tag != null) {
            LambdaQueryWrapper<PostTag> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PostTag::getTagId, tagId);
            long count = postTagMapper.selectCount(wrapper);
            tag.setPostCount((int) count);
            updateById(tag);
        }
    }

    @Override
    public List<Tag> getTagsByPostId(Integer postId) {
        LambdaQueryWrapper<PostTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostTag::getPostId, postId.longValue());
        List<PostTag> postTags = postTagMapper.selectList(wrapper);

        return postTags.stream()
                .map(pt -> tagMapper.selectById(pt.getTagId()))
                .filter(t -> t != null)
                .collect(Collectors.toList());
    }
}
