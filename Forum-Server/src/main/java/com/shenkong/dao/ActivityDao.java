package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Activity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  15:10
 * @Version: 1.0
 */
@Mapper
public interface ActivityDao extends BaseMapper<Activity> {

    @Select("select * from t_activity where activityId = #{id} and status = 2")
    Activity selectOneActivity(Integer id);

    @Select("select count(*) from t_activitydetails where activityId = #{activityId} and status = 2")
    Integer selectAmount(Integer activityId);

    @Select("select activityId from t_activitydetails where outUserId = #{outUserId} and status = 2")
    List<Integer> selectActivities(Integer outUserId);

    @Select("select activityId from t_outuser_activity where outUserId = #{outUserId}")
    List<Integer> selectLikes(Integer outUserId);

    @Select("select * from t_activity where activityId = #{activityId}")
    Activity selectActivityById(Integer activityId);
}
