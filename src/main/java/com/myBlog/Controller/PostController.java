package com.myBlog.Controller;

import com.myBlog.Dao.Post;
import com.myBlog.Dto.PostCreateDTO;
import com.myBlog.Dto.PostUpdateDTO;
import com.myBlog.Service.PostService;
import com.myBlog.Vo.PostDetailVO;
import com.myBlog.Vo.PostListVO;
import com.myBlog.Vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/post")
@Slf4j
public class PostController {
    @Autowired
    private PostService postService;
    
    @PostMapping
    public Result<String> sendPost(@RequestBody Post post, HttpServletRequest request) {
        try{
            // 获取当前用户ID
            Object userIdObj = request.getAttribute("userId");
            if (userIdObj == null) {
                return Result.fail("用户未登录");
            }
            
            // 安全地将userId转换为Integer类型
            Integer userId;
            if (userIdObj instanceof String) {
                userId = Integer.valueOf((String) userIdObj);
            } else if (userIdObj instanceof Integer) {
                userId = (Integer) userIdObj;
            } else {
                return Result.fail("用户ID格式错误");
            }
            
            postService.SendPost(post.getTitle(), post.getContent(), post.getAuthor(), userId);
            log.info("发布文章成功，用户 ID: {}, 作者：{}", userId, post.getAuthor());
            return Result.success("文章发布成功");
        } catch (Exception e){
            log.error("发布文章失败",e);
            return Result.fail("文章发布失败: " + e.getMessage());
        }
    }
    
    @DeleteMapping("/{title}")
    public Result<String> deletePost(@PathVariable String title, HttpServletRequest request) {
        try{
            // 获取当前用户ID
            Object userIdObj = request.getAttribute("userId");
            if (userIdObj == null) {
                return Result.fail("用户未登录");
            }
            
            // 安全地将userId转换为Integer类型
            Integer userId;
            if (userIdObj instanceof String) {
                userId = Integer.valueOf((String) userIdObj);
            } else if (userIdObj instanceof Integer) {
                userId = (Integer) userIdObj;
            } else {
                return Result.fail("用户ID格式错误");
            }
            
            postService.DeletePostByTitle(title, userId);
            log.info("删除文章成功");
            return Result.success("文章删除成功");
        } catch (Exception e){
            log.error("删除文章失败,title: {}",title,e);
            return Result.fail("文章删除失败: " + e.getMessage());
        }
    }
    
    @PutMapping("/title/{title}")
    public Result<String> updatePost(@PathVariable String title, @RequestBody Post post, HttpServletRequest request) {
        try{
            // 获取当前用户ID
            Object userIdObj = request.getAttribute("userId");
            if (userIdObj == null) {
                return Result.fail("用户未登录");
            }
            
            // 安全地将userId转换为Integer类型
            Integer userId;
            if (userIdObj instanceof String) {
                userId = Integer.valueOf((String) userIdObj);
            } else if (userIdObj instanceof Integer) {
                userId = (Integer) userIdObj;
            } else {
                return Result.fail("用户ID格式错误");
            }
            
            postService.UpdatePostByTitle(title, post.getContent(), post.getAuthor(), userId);
            log.info("更新文章成功，用户 ID: {}, 作者：{}", userId, post.getAuthor());
            return Result.success("文章更新成功");
        } catch (Exception e){
            log.error("更新文章失败,title: {}",title,e);
            return Result.fail("文章更新失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/author/{phoneNumber}")
    public Result<List<Post>> selectPostByAuthor(@PathVariable String phoneNumber) {
        try{
            List<Post> posts = postService.SelectPostByAuthor(phoneNumber);
            log.info("查询用户文章成功，电话号码：{}", phoneNumber);
            return Result.success(posts);
        } catch (Exception e){
            log.error("查询用户文章失败，phoneNumber: {}",phoneNumber,e);
            return Result.fail("查询文章失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/title/{keyword}")
    public Result<List<Post>> selectPostByTitleKeyword(@PathVariable String keyword) {
        try {
            List<Post> posts = postService.SelectPostByTitle(keyword);
            return Result.success(posts);
        } catch (Exception e) {
            log.error("查询文章失败, keyword: {}", keyword, e);
            return Result.fail("查询文章失败: " + e.getMessage());
        }
    }

    @PostMapping("/draft")
    public Result<Post> saveDraft(@RequestBody PostCreateDTO dto, HttpServletRequest request) {
        try {
            Long userId = getUserId(request);
            Post post = postService.saveDraft(dto, userId);
            return Result.success(post);
        } catch (Exception e) {
            log.error("保存草稿失败", e);
            return Result.fail("保存草稿失败: " + e.getMessage());
        }
    }

    @PostMapping("/publish")
    public Result<Post> publishPost(@RequestBody PostCreateDTO dto, HttpServletRequest request) {
        try {
            Long userId = getUserId(request);
            Post post = postService.publishPost(dto, userId);
            return Result.success(post);
        } catch (Exception e) {
            log.error("发布文章失败", e);
            return Result.fail("发布文章失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Post> updatePost(@PathVariable Integer id, @RequestBody PostUpdateDTO dto, HttpServletRequest request) {
        try {
            Long userId = getUserId(request);
            Post post = postService.updatePost(id, dto, userId);
            return Result.success(post);
        } catch (Exception e) {
            log.error("更新文章失败, id: {}", id, e);
            return Result.fail("更新文章失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<PostDetailVO> getPostDetail(@PathVariable Integer id) {
        try {
            PostDetailVO vo = postService.getPostDetail(id);
            postService.incrementViewCount(id);
            return Result.success(vo);
        } catch (Exception e) {
            log.error("获取文章详情失败, id: ", id, e);
            return Result.fail("获取文章详情失败: " + e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<List<PostListVO>> listPosts(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            List<PostListVO> posts = postService.listPosts(status, page, size);
            return Result.success(posts);
        } catch (Exception e) {
            log.error("获取文章列表失败", e);
            return Result.fail("获取文章列表失败: " + e.getMessage());
        }
    }

    @PostMapping("/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.fail("文件不能为空");
            }

            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String filename = UUID.randomUUID().toString() + extension;

            String uploadDir = "uploads/images/";
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Path filePath = uploadPath.resolve(filename);
            file.transferTo(filePath.toFile());

            String imageUrl = "/uploads/images/" + filename;
            return Result.success(imageUrl);
        } catch (IOException e) {
            log.error("上传图片失败", e);
            return Result.fail("上传图片失败: " + e.getMessage());
        }
    }

    /**
     * 上传封面图片（专门用于文章封面）
     */
    @PostMapping("/upload-cover")
    public Result<String> uploadCoverImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.fail("文件不能为空");
            }

            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.fail("只支持图片文件");
            }

            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                : ".jpg";
            
            String filename = "cover_" + UUID.randomUUID().toString() + extension;

            // 使用绝对路径，基于项目根目录
            String projectDir = System.getProperty("user.dir");
            String uploadDir = projectDir + File.separator + "uploads" + File.separator + "covers";
            
            // 确保目录存在
            File uploadPath = new File(uploadDir);
            if (!uploadPath.exists()) {
                uploadPath.mkdirs();
                log.info("创建封面图片上传目录: {}", uploadDir);
            }

            File destFile = new File(uploadDir, filename);
            file.transferTo(destFile);

            String coverUrl = "/uploads/covers/" + filename;
            log.info("封面图片上传成功: {}", coverUrl);
            return Result.success(coverUrl);
        } catch (IOException e) {
            log.error("上传封面图片失败", e);
            return Result.fail("上传封面图片失败: " + e.getMessage());
        }
    }

    /**
     * 更新文章封面图片
     */
    @PutMapping("/{id}/cover")
    public Result<String> updateCoverImage(
            @PathVariable Integer id,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "coverUrl", required = false) String coverUrl,
            HttpServletRequest request) {
        try {
            Long userId = getUserId(request);
            
            // 优先使用上传的文件
            if (file != null && !file.isEmpty()) {
                // 上传新图片
                String originalFilename = file.getOriginalFilename();
                String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : ".jpg";
                String filename = "cover_" + UUID.randomUUID().toString() + extension;
                
                // 使用绝对路径，基于项目根目录
                String projectDir = System.getProperty("user.dir");
                String uploadDir = projectDir + File.separator + "uploads" + File.separator + "covers";
                
                // 确保目录存在
                File uploadPath = new File(uploadDir);
                if (!uploadPath.exists()) {
                    uploadPath.mkdirs();
                    log.info("创建封面图片上传目录: {}", uploadDir);
                }
                
                File destFile = new File(uploadDir, filename);
                file.transferTo(destFile);
                coverUrl = "/uploads/covers/" + filename;
            }
            
            if (coverUrl == null || coverUrl.isEmpty()) {
                return Result.fail("请提供封面图片或URL");
            }
            
            // 更新文章封面
            PostUpdateDTO updateDTO = new PostUpdateDTO();
            updateDTO.setCoverImg(coverUrl);
            postService.updatePost(id, updateDTO, userId);
            
            log.info("更新文章封面成功，文章ID: {}, 封面URL: {}", id, coverUrl);
            return Result.success("封面更新成功");
        } catch (IOException e) {
            log.error("更新封面图片失败", e);
            return Result.fail("更新封面图片失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("更新封面图片失败", e);
            return Result.fail("更新封面图片失败: " + e.getMessage());
        }
    }

    /**
     * 删除文章封面图片
     */
    @DeleteMapping("/{id}/cover")
    public Result<String> deleteCoverImage(
            @PathVariable Integer id,
            HttpServletRequest request) {
        try {
            Long userId = getUserId(request);
            
            // 获取文章信息
            PostDetailVO post = postService.getPostDetail(id);
            if (post == null) {
                return Result.fail("文章不存在");
            }
            
            // 验证权限
            if (!post.getAuthorId().equals(userId)) {
                return Result.fail("无权限操作该文章");
            }
            
            // 清空封面
            PostUpdateDTO updateDTO = new PostUpdateDTO();
            updateDTO.setCoverImg(null);
            postService.updatePost(id, updateDTO, userId);
            
            log.info("删除文章封面成功，文章ID: {}", id);
            return Result.success("封面删除成功");
        } catch (Exception e) {
            log.error("删除封面图片失败", e);
            return Result.fail("删除封面图片失败: " + e.getMessage());
        }
    }

    private Long getUserId(HttpServletRequest request) {
        Object userIdObj = request.getAttribute("userId");
        if (userIdObj == null) {
            throw new RuntimeException("用户未登录");
        }

        if (userIdObj instanceof Long) {
            return (Long) userIdObj;
        } else if (userIdObj instanceof Integer) {
            return ((Integer) userIdObj).longValue();
        } else if (userIdObj instanceof String) {
            return Long.valueOf((String) userIdObj);
        } else {
            throw new RuntimeException("用户ID格式错误");
        }
    }
}