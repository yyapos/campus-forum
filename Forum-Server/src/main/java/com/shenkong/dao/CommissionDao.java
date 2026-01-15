package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Commission;
import org.apache.ibatis.annotations.Mapper;

import java.math.BigDecimal;

@Mapper
public interface CommissionDao extends BaseMapper<Commission> {

    // 查询合伙人分佣比例
    BigDecimal selectPartnerCommissionRate();
    // 修改所有合伙人分佣比例
    Integer updateAllPartnerCommissionRate(BigDecimal commissionRate);
    // 查询默认商家分佣比例
    BigDecimal selectDefaultCommissionRate();

    Integer delServices(Integer serviceId);
}
