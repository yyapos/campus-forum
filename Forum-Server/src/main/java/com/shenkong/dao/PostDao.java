package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Post;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  16:49
 * @Version: 1.0
 */
@Mapper
public interface PostDao extends BaseMapper<Post> {
}
