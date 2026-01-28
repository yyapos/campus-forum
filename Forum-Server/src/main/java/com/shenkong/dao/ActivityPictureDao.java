package com.shenkong.dao;

import com.shenkong.entity.ActivityPicture;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ActivityPictureDao {
    /** 插入单张图片 */
    int insert(ActivityPicture picture);

    /** 批量插入图片 */
    void batchInsert(List<ActivityPicture> pictureList);

    /** 根据ID更新图片（关联活动ID） */
    int updateById(ActivityPicture picture);

    /** 根据活动ID查询图片列表 */
    List<ActivityPicture> selectByActivityId(Integer activityId);
}