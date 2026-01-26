package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Comment;
import com.shenkong.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  17:37
 * @Version: 1.0
 */
@Mapper
public interface CommentDao extends BaseMapper<Comment> {
    List<Comment> selectFirstLevelCommentsByPostId(@Param("postId") Integer postId,Integer pageNum,Integer pageSize);

    @Select("select outUserName from t_outuser where outUserId = #{id}")
    String selectUserName( Integer id);

    List<Comment> selectRepliesByParentId(@Param("parentId") Integer parentId);

    @Update("update t_post set collectNum = collectNum+1 where postId = #{postId}")
    void addCommentAmount(Integer postId);

    @Update("update t_comment set commentLikeNum = commentLikeNum+1 where commentId  =#{id}")
    void likeComment(Integer id);

    @Update("update t_comment set commentLikeNum = commentLikeNum-1 where commentId  =#{id}")
    void unlikeComment(Integer id);

    @Select("select avatar from t_outuser where outUserId = #{userId}")
    String selectUserAvatar(Integer userId);

    @Select("select schoolName from t_school where schoolId = #{schoolId}")
    String selectUserSchool(Integer schoolId);

//    @Select("select schoolId from t_school where outUserId = #{userId}")
//    Integer getSchoolId(Integer userId);


    void addLikeComment(Integer id, Integer userId);

    void deleteLikeComment(Integer id, Integer userId);

    List<Integer> getLike(Integer userId);

    @Select("select count(*) from t_comment")
    Integer getTotal();

    List<Comment> getList(Integer id, Integer userId, Integer pageNum, Integer pageSize);

    @Select("select outUserName from t_outuser where outUserId = #{parentId}")
    String selectCommentName(Integer parentId);

    @Select("select userId from t_comment where commentId = #{parentId}")
    Integer selectCommentId(Integer parentId);

    @Select("select count(*) from t_comment where parentId = 0 and postId = #{postId}")
    Integer getTotal1(Integer postId);

    @Select("select * from t_post where postId = #{postId}")
    Post selectPostById(Integer postId);
}
