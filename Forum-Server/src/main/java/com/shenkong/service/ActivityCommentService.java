package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.ActivityComment;
import com.shenkong.util.Result;

import java.util.List;
import java.util.Map;

/**
 * 活动评论 Service 接口（对齐 CommentService 逻辑）
 */
public interface ActivityCommentService {

    // 1. 查询活动评论（含嵌套回复）+ 分页
    List<ActivityComment> getActivityCommentsWithReplies(Integer activityId, Integer userId, Integer pageNum, Integer pageSize);

    // 2. 新增活动评论
    Result<Integer> addComment(ActivityComment comment);

    // 3. 根据用户ID查询用户名
    String selectUserName(Integer userId);

    // 4. 更新活动评论数
    void addActivityCommentAmount(Integer activityId);

    // 5. 评论点赞（含关联记录）
    void likeComment(Integer id, Integer userId);

    // 6. 取消评论点赞（含关联记录）
    void unlikeComment(Integer id, Integer userId);

    // 7. 查询活动主评论列表（分页）
    Result<Map<String,Object>> listsMain(Integer activityId, Integer userId, Integer pageNum, Integer pageSize);

    // 8. 根据父评论ID查询回复对象用户名
    String selectCommentName(String parentId);

    // 9. 根据父评论ID查询评论发布者ID
    Integer selectCommentId(String parentId);

    // 10. 查询指定活动下一级评论总数
    Integer getTotal(Integer activityId);

    // 11. 查询我的活动评论（分页）
    Result<IPage<ActivityComment>> showMyComment(Integer pageNum, Integer pageSize, Integer userId);
}