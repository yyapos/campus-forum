package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 
 * @TableName t_comment
 */
@TableName(value ="t_comment")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Comment {
    /**
     * 评论Id
     */
    @TableId(value="commentId",type = IdType.AUTO)
    private Integer commentId;

    /**
     * 帖子Id
     */
    private Integer postId;

    /**
     * 评论人Id
     */
    private Integer userId;

    /**
     * 父评论Id
     */
    private Integer parentId;

    /**
     * 品论内容
     */
    private String commentContent;

    /**
     * 评论点赞数
     */
    private Integer commentLikeNum;

    @TableField(exist = false)
    private List<Comment> replyList;


    @TableField(exist = false)
    private String userName;


    @TableField(exist = false)
    private String avatar;

    @TableField(exist = false)
    private Integer isLike;

    private LocalDateTime commentTime;

    @TableField(exist = false)
    private String tocommentName;

    @TableField(exist = false)
    private String posttitle;


}