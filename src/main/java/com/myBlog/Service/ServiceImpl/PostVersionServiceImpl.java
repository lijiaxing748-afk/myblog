package com.myBlog.Service.ServiceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.myBlog.Dao.Post;
import com.myBlog.Dao.PostVersion;
import com.myBlog.Mapper.PostMapper;
import com.myBlog.Mapper.PostVersionMapper;
import com.myBlog.Service.PostVersionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PostVersionServiceImpl extends ServiceImpl<PostVersionMapper, PostVersion> implements PostVersionService {

    @Autowired
    private PostMapper postMapper;

    @Override
    @Transactional
    public void saveVersion(Integer postId, String title, String content, String markdownContent,
                           String changeSummary, Integer userId) {
        // 获取当前最大版本号
        Integer maxVersion = baseMapper.selectList(
                new LambdaQueryWrapper<PostVersion>()
                        .eq(PostVersion::getPostId, postId)
                        .orderByDesc(PostVersion::getVersionNumber)
                        .last("LIMIT 1")
        ).stream()
                .findFirst()
                .map(PostVersion::getVersionNumber)
                .orElse(0);

        PostVersion version = new PostVersion();
        version.setPostId(postId);
        version.setTitle(title);
        version.setContent(content);
        version.setMarkdownContent(markdownContent);
        version.setVersionNumber(maxVersion + 1);
        version.setChangeSummary(changeSummary);
        version.setCreatedBy(userId.longValue());
        save(version);
    }

    @Override
    public List<PostVersion> getVersionHistory(Integer postId) {
        return list(new LambdaQueryWrapper<PostVersion>()
                .eq(PostVersion::getPostId, postId)
                .orderByDesc(PostVersion::getVersionNumber));
    }

    @Override
    public PostVersion getVersion(Integer postId, Integer versionNumber) {
        return getOne(new LambdaQueryWrapper<PostVersion>()
                .eq(PostVersion::getPostId, postId)
                .eq(PostVersion::getVersionNumber, versionNumber));
    }

    @Override
    @Transactional
    public void rollbackToVersion(Integer postId, Integer versionNumber) {
        PostVersion version = getVersion(postId, versionNumber);
        if (version == null) {
            throw new RuntimeException("版本不存在");
        }

        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("文章不存在");
        }

        post.setTitle(version.getTitle());
        post.setContent(version.getContent());
        post.setMarkdownContent(version.getMarkdownContent());
        postMapper.updateById(post);
    }
}
