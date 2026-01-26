package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Activitydetails;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  16:21
 * @Version: 1.0
 */
@Mapper
public interface ActivitydetailsDao extends BaseMapper<Activitydetails> {
    @Update("update t_activity set likeNum = likeNum+1 where activityId = #{id}")
    void likeActivity(Integer id);

    @Update("update t_activity set likeNum = likeNum-1 where activityId = #{id}")
    void unlikeActivity(Integer id);

    void addLikeMessage(Integer id, Integer userId);

    // 取消点赞：删除关联记录（建议改方法名为 deleteLikeMessage，语义更清晰）
    void addunLikeMessage(Integer id, Integer userId);

    @Update("update t_activitydetails set status = #{status},delflag = 1 where activityId = #{activityId} and outUserId = #{userId}")
    Integer updateReviewStatus(Integer activityId, Integer userId, Integer status);
}
