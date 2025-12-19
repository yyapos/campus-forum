package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.OrderUserAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @Author 写你的名字
 * @Date 2025/12/18 下午8:53 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Mapper
public interface AddrManageDao extends BaseMapper<OrderUserAddress> {
}
