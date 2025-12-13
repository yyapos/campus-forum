package com.shenkong.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.OrderUserDTO;
import com.shenkong.entity.OrderUserAddress;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface OrderUserDao {
    /**
     * 校验用户ID是否存在
     */
    Integer checkOutUserIdExists(@Param("outUserId") Integer outUserId);

    /**
     * 查询用户默认地址
     */
    List<OrderUserDTO> selectDefaultAddressByOutUserId(@Param("outUserId") Integer outUserId);

    /**
     * 分页查询用户地址
     */
    IPage<OrderUserDTO> selectAddressByOutUserIdWithPage(IPage<OrderUserDTO> page, @Param("outUserId") Integer outUserId);

    /**
     * 插入用户地址（新增/存入地址簿）
     */
    void insertOutUserAddress(Map<String, Object> paramMap);
    /**
     * 校验地址ID是否存在
     */
    Integer selectCountByAddressId(@Param("outUserAddressId") Integer outUserAddressId);

    /**
     * 根据地址ID查询对应的用户ID（outUserId）
     */
    Integer selectOutUserIdByAddressId(@Param("outUserAddressId") Integer outUserAddressId);

    /**
     * 修改地址
     */
    Integer updateAddress(Map<String, Object> paramMap);
    /**
     * 根据地址ID查询原始地址详情（含所有字段）
     */
    OrderUserAddress selectAddressDetailById(@Param("outUserAddressId") Integer outUserAddressId);
    /**
     * 逻辑删除地址（更新delflag='1'）
     */
    Integer deleteAddressById(@Param("outUserAddressId") Integer outUserAddressId);
}