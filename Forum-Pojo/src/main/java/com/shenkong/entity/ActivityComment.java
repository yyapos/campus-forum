package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2026/1/31  16:42
 * @Version: 1.0
 */
@TableName("t_activity_comment")
@Data
public class ActivityComment {
    @TableId(type = IdType.AUTO)
    private Integer commentId;
    private Integer activityId;
    private Integer userId;
    private String parentId;

    private String commentContent;

    private Integer commentLikeNum;

    private LocalDateTime commentCreateTime;

    @TableField(exist = false)
    private List<ActivityComment> children;

    // 补充字段（非数据库字段）
    @TableField(exist = false)
    private String userName; // 评论者用户名
    @TableField(exist = false)
    private String avatar; // 评论者头像
    @TableField(exist = false)
    private Integer isLike; // 是否点赞（1/0）
    @TableField(exist = false)
    private String tocommentName; // 回复对象用户名
    @TableField(exist = false)
    private String activityTitle;
}
