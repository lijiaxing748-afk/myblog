package com.myBlog.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.myBlog.Dao.Post;
import com.myBlog.Dto.PostCreateDTO;
import com.myBlog.Dto.PostUpdateDTO;
import com.myBlog.Vo.PostDetailVO;
import com.myBlog.Vo.PostListVO;

import java.util.List;

public interface PostService extends IService<Post> {
    void SendPost(String title, String content, String author, Integer userId);
    void DeletePostByTitle(String title, Integer userId);
    void UpdatePostByTitle(String title, String content, String author, Integer userId);
    List<Post> SelectPostByAuthor(String author);
    List<Post> SelectPostByTitle(String keyword);

    // 新增方法
    Post saveDraft(PostCreateDTO dto, Long userId);
    Post publishPost(PostCreateDTO dto, Long userId);
    Post updatePost(Integer postId, PostUpdateDTO dto, Long userId);
    PostDetailVO getPostDetail(Integer postId);
    List<PostListVO> listPosts(String status, Integer page, Integer size);
    void incrementViewCount(Integer postId);
}