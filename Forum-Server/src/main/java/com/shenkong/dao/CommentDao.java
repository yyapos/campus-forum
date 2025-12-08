package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  17:37
 * @Version: 1.0
 */
@Mapper
public interface CommentDao extends BaseMapper<Comment> {
    List<Comment> selectFirstLevelCommentsByPostId(@Param("postId") Integer postId);

    List<Comment> selectRepliesByParentId(@Param("parentId") Integer parentId);
}
