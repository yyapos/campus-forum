package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Role;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/11/29  10:00
 * @Version: 1.0
 */
@Mapper

public interface RoleDao extends BaseMapper<Role> {
    int insertRoleMenu(Role role);

    @Delete("delete from t_role_menu where roleId=#{roleId}")
    int deleteRoleMenu(int roleId);


    @Select("select roleName from t_role")
    List<String> getRoleNames();
}
