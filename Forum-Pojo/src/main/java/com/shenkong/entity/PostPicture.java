package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 帖子图片关联表实体类
 */
@TableName(value = "t_post_picture")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostPicture {
    /**
     * 图片ID（自增主键）
     */
    @TableId(value = "pictureId", type = IdType.AUTO)
    private Integer pictureId;

    /**
     * 关联的帖子ID
     */
    private Integer postId;

    /**
     * 图片URL/存储路径
     */
    private String img;

    /**
     * 图片上传时间
     */
    private LocalDateTime createTime;
}