package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  16:49
 * @Version: 1.0
 */
@Mapper
public interface PostDao extends BaseMapper<Post> {

    @Update("update t_post set likeNum = likeNum+1 where postId = #{id}")
    void likePost(Integer id);

    @Update("update t_post set likeNum = likeNum-1 where postId = #{id}")
    void unlikePost(Integer id);

    @Update("update t_post set forwardNum = forwardNum+1 where postId = #{id}")
    void sharePost(Integer id);

    @Update("update t_post set forwardNum = forwardNum-1 where postId = #{id}")
    void unsharePost(Integer id);

    @Select("select outUserName from t_outuser where outUserId = #{id}")
    String selectUserNameByUserId(Integer id);

    @Select("select avatar from t_outuser where outUserId = #{id}")
    String selectUserAvatarByUserId(Integer userId);

    @Select("select schoolName from t_school where schoolId = #{schoolId}")
    String selectUserSchoolByUserId(Integer schoolId);

    @Select("select schoolId from t_outuser where outUserId = #{userId}")
    Integer getSchoolIdByOutUserId(Integer userId);
}
