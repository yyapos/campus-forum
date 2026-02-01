package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Activity;
import com.shenkong.entity.ActivityComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 活动评论 Dao 层（对齐 CommentDao 逻辑）
 */
@Mapper
public interface ActivityCommentDao extends BaseMapper<ActivityComment> {

    // 1. 分页查询指定活动的一级评论（parentId = "0"）
    List<ActivityComment> selectFirstLevelCommentsByActivityId(@Param("activityId") Integer activityId,
                                                               @Param("pageNum") Integer pageNum,
                                                               @Param("pageSize") Integer pageSize);

    // 2. 根据父评论ID查询所有回复
    List<ActivityComment> selectRepliesByParentId(@Param("parentId") String parentId);

    // 3. 根据用户ID查询用户名（复用帖子评论的查询逻辑）
    @Select("select outUserName from t_outuser where outUserId = #{userId}")
    String selectUserName(Integer userId);

    // 4. 根据用户ID查询用户头像
    @Select("select avatar from t_outuser where outUserId = #{userId}")
    String selectUserAvatar(Integer userId);

    // 5. 更新活动评论数（注意：需给 t_activity 表新增 commentNum 字段）
    @Update("update t_activity set commentNum = commentNum+1 where activityId = #{activityId}")
    void addActivityCommentAmount(Integer activityId);

    // 6. 评论点赞：点赞数+1
    @Update("update t_activity_comment set commentLikeNum = commentLikeNum+1 where commentId  =#{id}")
    void likeComment(Integer id);

    // 7. 取消点赞：点赞数-1
    @Update("update t_activity_comment set commentLikeNum = commentLikeNum-1 where commentId  =#{id}")
    void unlikeComment(Integer id);

    // 8. 新增用户-活动评论点赞关联记录
    void addLikeComment(Integer id, Integer userId);

    // 9. 删除用户-活动评论点赞关联记录
    void deleteLikeComment(Integer id, Integer userId);

    // 10. 查询用户点赞过的所有活动评论ID
    List<Integer> getLike(Integer userId);

    // 11. 查询指定活动下一级评论总数
    @Select("select count(*) from t_activity_comment where parentId = '0' and activityId = #{activityId}")
    Integer getTotalByActivityId(Integer activityId);

    // 12. 按活动ID+用户ID分页查询评论
    List<ActivityComment> getList(@Param("activityId") Integer activityId,
                                  @Param("userId") Integer userId,
                                  @Param("pageNum") Integer pageNum,
                                  @Param("pageSize") Integer pageSize);

    // 13. 根据父评论ID查询评论发布者ID
    @Select("select userId from t_activity_comment where commentId = #{parentId}")
    Integer selectCommentId(String parentId);

    // 14. 根据用户ID查询回复对象的用户名
    @Select("select outUserName from t_outuser where outUserId = #{userId}")
    String selectCommentName(Integer userId);

    // 15. 根据活动ID查询活动信息（用于填充活动标题）
    @Select("select * from t_activity where activityId = #{activityId}")
    Activity selectActivityById(Integer activityId);

    // 16. 查询所有活动评论总数（用于分页）
    @Select("select count(*) from t_activity_comment")
    Integer getTotal();
}