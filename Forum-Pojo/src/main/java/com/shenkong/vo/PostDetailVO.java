package com.shenkong.vo;

import com.shenkong.entity.Comment;
import com.shenkong.entity.Post;
import lombok.Data;

import java.util.List;

@Data
public class PostDetailVO {
    private Post post; // 帖子基础信息
    private List<Comment> comments; // 评论列表
    private Integer total; // 评论总数
    private Integer current; // 当前页码
    private Integer page; // 分页大小

    // 新增/确认：图片URL列表字段
    private List<String> imgUrls;

    // 其他字段...
}