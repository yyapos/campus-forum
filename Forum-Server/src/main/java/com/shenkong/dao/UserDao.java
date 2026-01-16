package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Update;

/**
 * @Author 写你的名字
 * @Date 2025/11/28 上午11:41 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Mapper
public interface UserDao extends BaseMapper<User> {
    @Update("UPDATE t_user SET  lastLoginTime=NOW() WHERE userId = #{userId}")
        int updateLastLoginTime(@Param("userId") Integer userId);

}
