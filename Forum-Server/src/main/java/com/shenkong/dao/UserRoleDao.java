package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.UserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserRoleDao extends BaseMapper<UserRole> {
    List<UserRole> selectRoleIdByUserIds (@Param("userIds")List<Integer> userIds);
    List<Integer> selectRoleIdsByUserId(@Param("userId") Integer userId);
}