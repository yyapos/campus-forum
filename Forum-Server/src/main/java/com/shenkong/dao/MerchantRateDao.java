package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.MerchantRate;
import org.apache.ibatis.annotations.Mapper;

import java.math.BigDecimal;

@Mapper
public interface MerchantRateDao extends BaseMapper<MerchantRate> {

    // 查询商家默认比例
    BigDecimal getDefaultCommissionRate();

    // 更改商家默认分佣比例
    int updateDefaultCommissionRate(BigDecimal commissionRate);

    // 获取合伙人分佣比例
    BigDecimal getPartnerCommissionRate();
}
