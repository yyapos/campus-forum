package com.shenkong.dao;

import com.shenkong.entity.ActivityPicture;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ActivityPictureDao {
    // 插入单张图片记录
    @Insert("INSERT INTO t_activity_picture (img, createTime) VALUES (#{img}, #{createTime})")
    int insert(ActivityPicture picture);

    // 批量关联图片到活动（更新activityId）
    @Update("<script>" +
            "UPDATE t_activity_picture SET activityId = #{activityId} " +
            "WHERE pictureId IN " +
            "<foreach collection='pictureIds' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            "</script>")
    int batchUpdateActivityId(@Param("activityId") Integer activityId, @Param("pictureIds") List<Integer> pictureIds);

    // 根据活动ID查询图片列表
    @Select("SELECT * FROM t_activity_picture WHERE activityId = #{activityId}")
    List<ActivityPicture> selectByActivityId(Integer activityId);

    // 获取最后插入的图片ID（自增主键）
    @Select("SELECT LAST_INSERT_ID()")
    Integer getLastInsertId();
}