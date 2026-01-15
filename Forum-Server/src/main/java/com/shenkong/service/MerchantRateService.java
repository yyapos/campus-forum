package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.MerchantRate;
import com.shenkong.util.Result;

import java.math.BigDecimal;

public interface MerchantRateService {

    /**
     * 查询商家分佣比例列表
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 查询结果
     */
    IPage<MerchantRate> getMerchantRateList(Integer pageNum, Integer pageSize);


    /**
     * 根据商家名模糊查询商家分佣比例列表
     * @param pageNum 页码
     * @param pageSize 页大小
     * @param merchantName 商家名
     * @return 添加结果
     */
    IPage<MerchantRate> getMerchantRateListByName(Integer pageNum, Integer pageSize, String merchantName);

    /**
     * 删除商家分佣比例
     * @param merchantRateId 商家分佣比例id
     * @return 删除结果
     */
    Result<Integer> delMerchantRate(Integer merchantRateId);


    /**
     * 获取商家默认分佣比例
     * @return 获取结果
     */
    Result<BigDecimal> getDefaultCommissionRate();

    /**
     * 更新商家默认分佣比例
     * @param commissionRate 分佣比例
     * @return 更新结果
     */
    Result<Integer> updateDefaultCommissionRate(String commissionRate);

    /**
     * 修改单个商家方分佣比例
     * @return 结果
     */
    Result<Integer> updateMerchantCommissionRate(Integer merchantRateId, String commissionRate);
}
