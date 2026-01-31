package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.ActivityComment;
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
public interface ActivityCommentDao extends BaseMapper<ActivityComment> {
    /**
     * 根据活动ID查询所有一级评论ID
     * @param id 活动ID
     * @return 一级评论ID列表
     */
    @Select("SELECT * FROM t_activity_comment WHERE activityId = #{id} AND parentId=#{parentId}")
    List<ActivityComment> selectFirstIdsByActivityId(Integer id, Integer parentId);
}
