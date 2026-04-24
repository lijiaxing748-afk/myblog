package com.myBlog.Service.ServiceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.myBlog.Dao.*;
import com.myBlog.Dto.PostCreateDTO;
import com.myBlog.Dto.PostUpdateDTO;
import com.myBlog.Mapper.*;
import com.myBlog.Service.CategoryService;
import com.myBlog.Service.PostService;
import com.myBlog.Service.PostVersionService;
import com.myBlog.Service.TagService;
import com.myBlog.Util.MarkdownUtil;
import com.myBlog.Vo.PostDetailVO;
import com.myBlog.Vo.PostListVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {
    @Autowired
    private RedisTemplate<String,Object> redisTemplate;
    @Autowired
    private PostMapper postMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private TagService tagService;
    @Autowired
    private PostCategoryMapper postCategoryMapper;
    @Autowired
    private PostTagMapper postTagMapper;
    @Autowired
    private PostVersionService postVersionService;
    
    @Override
    public void SendPost(String title, String content, String author, Integer userId) {
        if(title == null || content == null){
            throw new RuntimeException("参数错误");
        }
        Post post = new Post();
        post.setTitle(title);
        post.setContent(content);
        post.setAuthor(author);  // 设置作者名称（用于显示）
        post.setAuthorId(userId.longValue());  // 设置作者 ID（用于权限控制）
        postMapper.insert(post);
        redisTemplate.opsForValue().set("post:"+post.getTitle(),post);
        log.info("保存文章成功，标题：{}, 作者：{}, 作者 ID: {}", title, author, userId);
    }
    
    @Override
    public void UpdatePostByTitle(String title, String content, String author, Integer userId) {
        // 先从数据库查找文章，确保是当前用户的文章
        LambdaQueryWrapper<Post> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Post::getTitle, title);
        queryWrapper.eq(Post::getAuthorId, userId);
        Post post = postMapper.selectOne(queryWrapper);

        if(post == null){
            throw new RuntimeException("文章不存在或无权限更新");
        }
        post.setContent(content);
        post.setAuthor(author);  // 可以更新作者名称
        postMapper.updateById(post);

        // 更新缓存
        redisTemplate.opsForValue().set("post:"+title, post);
        log.info("更新文章成功，标题：{}, 作者：{}, 用户 ID: {}", title, author, userId);
    }

    @Override
    public void DeletePostByTitle(String title, Integer userId) {
        if (title == null || title.trim().isEmpty()) {
            throw new RuntimeException("文章标题不能为空");
        }
        
        if (userId == null) {
            throw new RuntimeException("用户 ID 不能为空");
        }
        
        // 先从数据库查找文章，确保是当前用户的文章
        LambdaQueryWrapper<Post> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Post::getTitle, title);
        queryWrapper.eq(Post::getAuthorId, userId);
        List<Post> posts = postMapper.selectList(queryWrapper);
        
        if(posts.isEmpty()){
            // 检查文章是否存在（但不属于当前用户）
            LambdaQueryWrapper<Post> checkWrapper = new LambdaQueryWrapper<>();
            checkWrapper.eq(Post::getTitle, title);
            Post existingPost = postMapper.selectOne(checkWrapper);
            
            if(existingPost != null) {
                log.warn("用户 {} 尝试删除不属于他的文章 '{}'", userId, title);
                throw new RuntimeException("无权限删除该文章（文章存在但作者不是您）");
            } else {
                log.warn("用户 {} 尝试删除不存在的文章 '{}'", userId, title);
                throw new RuntimeException("文章不存在，请确认标题是否正确");
            }
        }
        
        // 删除所有匹配的文章（同一用户可能创建了同名文章）
        for(Post post : posts) {
            postMapper.deleteById(post.getId());
            redisTemplate.delete("post:" + title);
            log.info("已删除文章 ID: {}, 标题：{}", post.getId(), post.getTitle());
        }
        log.info("删除文章成功，用户：{}, 标题：{}", userId, title);
    }
    
    @Override
    public List<Post> SelectPostByAuthor(String phoneNumber) {
        if(phoneNumber == null)
            throw new RuntimeException("参数错误");
        
        // 根据电话号码查询用户 ID
        LambdaQueryWrapper<com.myBlog.Dao.User> userQueryWrapper = new LambdaQueryWrapper<>();
        userQueryWrapper.eq(com.myBlog.Dao.User::getPhoneNumber, phoneNumber);
        com.myBlog.Dao.User user = userMapper.selectOne(userQueryWrapper);
        
        if(user == null) {
            throw new RuntimeException("用户不存在，请确认电话号码是否正确");
        }
        
        // 查询该用户的所有文章
        LambdaQueryWrapper<Post> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Post::getAuthorId, user.getId());
        lambdaQueryWrapper.orderByDesc(Post::getCreatedAt);
        return postMapper.selectList(lambdaQueryWrapper);
    }
    
    @Override
    public List<Post> SelectPostByTitle(String keyword) {
        if(keyword == null)
            throw new RuntimeException("参数错误");
        LambdaQueryWrapper<Post> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        //使用like进行模糊匹配
        lambdaQueryWrapper.like(Post::getTitle,keyword);
        return postMapper.selectList(lambdaQueryWrapper);
    }

    @Override
    @Transactional
    public Post saveDraft(PostCreateDTO dto, Long userId) {
        Post post = new Post();
        BeanUtils.copyProperties(dto, post);
        post.setAuthorId(userId);
        post.setStatus("draft");

        // 设置 author 字段（优先获取用户名，如果没有则使用默认值）
        if (post.getAuthor() == null || post.getAuthor().isEmpty()) {
            User user = userMapper.selectById(userId);
            post.setAuthor(user != null ? user.getUsername() : "用户" + userId);
        }

        if (dto.getMarkdownContent() != null) {
            post.setMarkdownContent(dto.getMarkdownContent());
            post.setHtmlContent(MarkdownUtil.markdownToHtml(dto.getMarkdownContent()));
            post.setWordCount(MarkdownUtil.countWords(dto.getMarkdownContent()));
            post.setReadingTime(MarkdownUtil.calculateReadingTime(dto.getMarkdownContent(), 60));

            if (post.getSummary() == null || post.getSummary().isEmpty()) {
                post.setSummary(MarkdownUtil.generateSummary(dto.getMarkdownContent(), 200));
            }
        }

        postMapper.insert(post);
        saveCategoriesAndTags(post.getId(), dto.getCategoryIds(), dto.getTagNames());
        log.info("保存草稿成功，文章ID: {}, 用户ID: {}", post.getId(), userId);
        return post;
    }

    @Override
    @Transactional
    public Post publishPost(PostCreateDTO dto, Long userId) {
        log.info("===== 发布文章开始 =====");
        log.info("DTO 数据 - 标题: {}, coverImg: {}, bannerImg: {}, status: {}", 
            dto.getTitle(), dto.getCoverImg(), dto.getBannerImg(), dto.getStatus());
        log.info("DTO 完整内容: {}", dto.toString());
        
        Post post = new Post();
        BeanUtils.copyProperties(dto, post);
        
        log.info("BeanUtils 复制后 - post.title: {}, post.coverImg: {}, post.bannerImg: {}, post.markdownContent: {}", 
            post.getTitle(), post.getCoverImg(), post.getBannerImg(), post.getMarkdownContent());
        
        // 查询用户信息，获取用户名并设置 author 字段
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        post.setAuthor(user.getUsername());  // 设置作者名称
        post.setAuthorId(userId);
        post.setStatus("published");
        post.setPublishTime(LocalDateTime.now());
        
        // ⚠️ 确保 coverImg 和 bannerImg 被正确设置（即使为 null 也要显式设置）
        if (dto.getCoverImg() != null && !dto.getCoverImg().trim().isEmpty()) {
            post.setCoverImg(dto.getCoverImg());
            log.info("✅ 设置封面 URL: {}", dto.getCoverImg());
        } else {
            log.warn("⚠️ 封面 URL 为空，文章将没有封面");
            post.setCoverImg(null);  // 显式设置为 null
        }
        
        if (dto.getBannerImg() != null && !dto.getBannerImg().trim().isEmpty()) {
            post.setBannerImg(dto.getBannerImg());
            log.info("✅ 设置 Banner URL: {}", dto.getBannerImg());
        } else {
            post.setBannerImg(null);
        }

        if (dto.getMarkdownContent() != null) {
            post.setMarkdownContent(dto.getMarkdownContent());
            // 将 markdownContent 也复制到 content 字段（用于兼容性）
            post.setContent(dto.getMarkdownContent());
            post.setHtmlContent(MarkdownUtil.markdownToHtml(dto.getMarkdownContent()));
            post.setWordCount(MarkdownUtil.countWords(dto.getMarkdownContent()));
            post.setReadingTime(MarkdownUtil.calculateReadingTime(dto.getMarkdownContent(), 60));

            if (post.getSummary() == null || post.getSummary().isEmpty()) {
                post.setSummary(MarkdownUtil.generateSummary(dto.getMarkdownContent(), 200));
            }
        }

        log.info("插入数据库前 - post.title: {}, post.author: {}, post.coverImg: {}, post.bannerImg: {}, post.content length: {}", 
            post.getTitle(), post.getAuthor(), post.getCoverImg(), post.getBannerImg(), post.getContent() != null ? post.getContent().length() : 0);
        postMapper.insert(post);
        log.info("插入数据库后 - post.id: {}, post.coverImg: {}", post.getId(), post.getCoverImg());
        
        saveCategoriesAndTags(post.getId(), dto.getCategoryIds(), dto.getTagNames());
        postVersionService.saveVersion(post.getId(), post.getTitle(), post.getContent(),
            post.getMarkdownContent(), "初始发布", userId.intValue());
        log.info("===== 发布文章成功，文章ID: {}, 用户ID: {}, 封面URL: {} =====", post.getId(), userId, post.getCoverImg());
        return post;
    }

    @Override
    @Transactional
    public Post updatePost(Integer postId, PostUpdateDTO dto, Long userId) {
        log.info("===== 更新文章开始 =====");
        log.info("文章ID: {}, DTO coverImg: {}, DTO bannerImg: {}", postId, dto.getCoverImg(), dto.getBannerImg());
        
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("文章不存在");
        }
        if (!post.getAuthorId().equals(userId)) {
            throw new RuntimeException("无权限修改该文章");
        }
        
        log.info("更新前 - post.coverImg: {}, post.bannerImg: {}", post.getCoverImg(), post.getBannerImg());

        // ⚠️ 注意：BeanUtils.copyProperties 会复制 null 值，需要手动处理
        if (dto.getTitle() != null) {
            post.setTitle(dto.getTitle());
        }
        if (dto.getCoverImg() != null) {
            post.setCoverImg(dto.getCoverImg());
            log.info("设置封面 URL: {}", dto.getCoverImg());
        }
        if (dto.getBannerImg() != null) {
            post.setBannerImg(dto.getBannerImg());
        }
        if (dto.getSummary() != null) {
            post.setSummary(dto.getSummary());
        }
        if (dto.getStatus() != null) {
            post.setStatus(dto.getStatus());
        }

        if (dto.getMarkdownContent() != null) {
            post.setMarkdownContent(dto.getMarkdownContent());
            post.setHtmlContent(MarkdownUtil.markdownToHtml(dto.getMarkdownContent()));
            post.setWordCount(MarkdownUtil.countWords(dto.getMarkdownContent()));
            post.setReadingTime(MarkdownUtil.calculateReadingTime(dto.getMarkdownContent(), 60));
        }

        log.info("更新后 - post.coverImg: {}, post.bannerImg: {}", post.getCoverImg(), post.getBannerImg());
        postMapper.updateById(post);

        if (dto.getCategoryIds() != null || dto.getTagNames() != null) {
            deleteCategoriesAndTags(postId);
            saveCategoriesAndTags(postId, dto.getCategoryIds(), dto.getTagNames());
        }

        if (dto.getChangeSummary() != null) {
            postVersionService.saveVersion(postId, post.getTitle(), post.getContent(),
                post.getMarkdownContent(), dto.getChangeSummary(), userId.intValue());
        }

        redisTemplate.delete("post:detail:" + postId);
        log.info("===== 更新文章成功，文章ID: {}, 用户ID: {} =====", postId, userId);
        return post;
    }

    @Override
    public PostDetailVO getPostDetail(Integer postId) {
        String cacheKey = "post:detail:" + postId;
        PostDetailVO cached = (PostDetailVO) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("文章不存在");
        }

        PostDetailVO vo = new PostDetailVO();
        BeanUtils.copyProperties(post, vo);

        List<Category> categories = categoryService.getCategoriesByPostId(postId);
        vo.setCategories(categories);

        List<Tag> tags = tagService.getTagsByPostId(postId);
        vo.setTags(tags);

        redisTemplate.opsForValue().set(cacheKey, vo);
        return vo;
    }

    @Override
    public List<PostListVO> listPosts(String status, Integer page, Integer size) {
        Page<Post> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.isEmpty()) {
            wrapper.eq(Post::getStatus, status);
        }

        wrapper.orderByDesc(Post::getIsTop, Post::getPublishTime);
        Page<Post> result = postMapper.selectPage(pageObj, wrapper);

        return result.getRecords().stream().map(post -> {
            PostListVO vo = new PostListVO();
            BeanUtils.copyProperties(post, vo);
            
            // 将分类对象列表转换为分类名称列表
            List<Category> categories = categoryService.getCategoriesByPostId(post.getId());
            vo.setCategoryNames(categories.stream()
                .map(Category::getName)
                .collect(Collectors.toList()));
            
            // 将标签对象列表转换为标签名称列表
            List<Tag> tags = tagService.getTagsByPostId(post.getId());
            vo.setTagNames(tags.stream()
                .map(Tag::getName)
                .collect(Collectors.toList()));
            
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public void incrementViewCount(Integer postId) {
        Post post = postMapper.selectById(postId);
        if (post != null) {
            post.setViewCount((post.getViewCount() == null ? 0 : post.getViewCount()) + 1);
            postMapper.updateById(post);
            redisTemplate.delete("post:detail:" + postId);
        }
    }

    private void saveCategoriesAndTags(Integer postId, List<Integer> categoryIds, List<String> tagNames) {
        if (categoryIds != null && !categoryIds.isEmpty()) {
            for (Integer categoryId : categoryIds) {
                PostCategory pc = new PostCategory();
                pc.setPostId(postId);
                pc.setCategoryId(categoryId);
                postCategoryMapper.insert(pc);
                categoryService.updatePostCount(categoryId);
            }
        }

        if (tagNames != null && !tagNames.isEmpty()) {
            for (String tagName : tagNames) {
                Tag tag = tagService.getOrCreateTag(tagName);
                PostTag pt = new PostTag();
                pt.setPostId(postId);
                pt.setTagId(tag.getId());
                postTagMapper.insert(pt);
                tagService.updatePostCount(tag.getId());
            }
        }
    }

    private void deleteCategoriesAndTags(Integer postId) {
        LambdaQueryWrapper<PostCategory> pcWrapper = new LambdaQueryWrapper<>();
        pcWrapper.eq(PostCategory::getPostId, postId);
        List<PostCategory> categories = postCategoryMapper.selectList(pcWrapper);
        for (PostCategory pc : categories) {
            postCategoryMapper.deleteById(pc.getId());
            categoryService.updatePostCount(pc.getCategoryId());
        }

        LambdaQueryWrapper<PostTag> ptWrapper = new LambdaQueryWrapper<>();
        ptWrapper.eq(PostTag::getPostId, postId);
        List<PostTag> tags = postTagMapper.selectList(ptWrapper);
        for (PostTag pt : tags) {
            postTagMapper.deleteById(pt.getId());
            tagService.updatePostCount(pt.getTagId());
        }
    }
}