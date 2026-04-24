package com.myBlog.Dao;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 新闻热度动态表实体类 - 存储实时指标
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("news_hot_metrics")
public class NewsHotMetrics implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 关联news_article主键
     */
    @TableId
    private Long newsId;
    
    /**
     * 原始热度数值
     */
    @TableField("hot_value")
    private Integer hotValue;
    
    /**
     * 经过算法计算后的综合得分
     */
    @TableField("hot_score")
    private Double hotScore;
    
    /**
     * 本站阅读量
     */
    @TableField("view_count")
    private Integer viewCount;
    
    /**
     * 趋势(1:上升, 0:持平, -1:下降)
     */
    @TableField("hot_trend")
    private Integer hotTrend;
    
    /**
     * 最后更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
