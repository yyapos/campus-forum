package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Role;
import org.apache.ibatis.annotations.Mapper;

import java.text.DecimalFormat;
import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/11/29  10:00
 * @Version: 1.0
 */
@Mapper
public interface RoleDao extends BaseMapper<Role> {

}
