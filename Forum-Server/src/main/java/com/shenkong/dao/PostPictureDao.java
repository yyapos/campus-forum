package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.PostPicture;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 帖子图片Dao层
 */
@Mapper
public interface PostPictureDao extends BaseMapper<PostPicture> {
    /**
     * 根据帖子ID查询图片列表
     */
    List<PostPicture> selectByPostId(@Param("postId") Integer postId);

    /**
     * 批量插入图片（可选，提升效率）
     */
    void batchInsert(@Param("list") List<PostPicture> pictureList);
}