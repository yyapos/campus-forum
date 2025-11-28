package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.pojo.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author 写你的名字
 * @Date 2025/11/28 上午11:41 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Mapper
public interface UserDao extends BaseMapper<User> {
}
