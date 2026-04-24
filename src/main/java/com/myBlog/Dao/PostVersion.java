package com.myBlog.Dao;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("post_version")
public class PostVersion implements Serializable {
    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("post_id")
    private Integer postId;

    @TableField("title")
    private String title;

    @TableField("content")
    private String content;

    @TableField("markdown_content")
    private String markdownContent;

    @TableField("version_number")
    private Integer versionNumber;

    @TableField("change_summary")
    private String changeSummary;

    @TableField("created_by")
    private Long createdBy;  // 关联user表的id

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
