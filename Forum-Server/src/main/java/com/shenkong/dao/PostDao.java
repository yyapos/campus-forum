package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.entity.Post;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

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


    void addLikeMessage(Integer id, Integer userId);

    // 取消点赞：删除关联记录（建议改方法名为 deleteLikeMessage，语义更清晰）
    void addunLikeMessage(Integer id, Integer userId);

    // 修复：返回值改为 List<Integer>，指定泛型，类型安全
    List<Integer> getIsLike(Integer userId);

    // PostDao.java 中新增方法
    @Select("SELECT p.*, u.outUserName, u.avatar, s.schoolName " +
            "FROM t_post p " +
            "LEFT JOIN t_outuser u ON p.userId = u.outUserId " +
            "LEFT JOIN t_school s ON u.schoolId = s.schoolId " +
            "WHERE p.delflag = '0' " +
            "ORDER BY p.publishTime DESC")
    IPage<Post> selectPostWithUserInfo(Page<Post> page, @Param("postTitle") String postTitle, @Param("publishTime") LocalDateTime publishTime);

    List<Integer> getLike(Integer id);

    // 在PostDao接口中新增
    /**
     * 根据帖子ID查询图片URL列表
     */
    @Select("select img from t_post_picture where postId = #{postId}")
    List<String> selectImgUrlsByPostId(@Param("postId") Integer postId);

    @Select("select count(*) from t_post where userId = #{outUserId}")
    int getPostAmount(Integer outUserId);

    @Select("select count(*) from t_activity where outUserId = #{outUserId}")
    int getAccticityAmount(Integer outUserId);

    @Select("select count(*) from t_notice")
    int getNoticeAmount();


    Integer getPostCountBySchoolId(Integer schoolId);

    Integer getUserCountBySchoolId(Integer schoolId);
}

