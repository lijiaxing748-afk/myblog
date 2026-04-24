package com.myBlog.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.myBlog.Dao.PostVersion;

import java.util.List;

public interface PostVersionService extends IService<PostVersion> {

    /**
     * 保存文章版本
     */
    void saveVersion(Integer postId, String title, String content, String markdownContent,
                     String changeSummary, Integer userId);

    /**
     * 获取文章版本历史
     */
    List<PostVersion> getVersionHistory(Integer postId);

    /**
     * 获取指定版本
     */
    PostVersion getVersion(Integer postId, Integer versionNumber);

    /**
     * 回滚到指定版本
     */
    void rollbackToVersion(Integer postId, Integer versionNumber);
}
