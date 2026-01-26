package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @TableName t_post
 */
@TableName(value ="t_post")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Post {
    /**
     * 帖子Id
     */
    @TableId(value="postId",type = IdType.AUTO)
    private Integer postId;

    /**
     * 帖子标题
     */
    private String postTitle;

    @TableField(exist = false)
    private Integer schoolId;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;

    /**
     * 点赞数
     */
    private Integer likeNum;

    /**
     * 转发数
     */
    private Integer forwardNum;

    /**
     * 收藏数
     */
    private Integer collectNum;

    /**
     * 审核状态
     */
    private String status;

    /**
     * 帖子内容
     */
    private String postContent;

    /**
     * 发布人Id
     */
    private Integer userId;

    /**
     * 是否删除(0否1是)
     */
    private String delflag;

    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private String avatar;

    @TableField(exist = false)
    private String  schoolName;

    @TableField(exist = false)
    private Integer isLike;

    @TableField(exist = false)
    private List<Integer> pictureIds;

    /**
     * 帖子图片URL列表（非数据库字段，用于前端展示）
     */
    @TableField(exist = false)
    private List<String> imgUrls;



}