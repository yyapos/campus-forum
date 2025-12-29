package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.MerchantRateDao;
import com.shenkong.entity.MerchantRate;
import com.shenkong.service.MerchantRateService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class MerchantRateServiceImpl implements MerchantRateService {

    @Autowired
    private MerchantRateDao merchantRateDao;

    /**
     * 获取商家佣金比例列表
     *
     * @param pageNum  页码
     * @param pageSize 页大小
     * @return 商家佣金比例列表
     */
    @Override
    public IPage<MerchantRate> getMerchantRateList(Integer pageNum, Integer pageSize) {
        Page<MerchantRate> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MerchantRate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MerchantRate::getDelFlag, "0");
        return merchantRateDao.selectPage(page, queryWrapper);
    }

    /**
     * 根据商家名模糊查询商家佣金比例列表
     *
     * @param pageNum      页码
     * @param pageSize     页大小
     * @param merchantName 商家名
     * @return 商家佣金比例列表
     */
    @Override
    public IPage<MerchantRate> getMerchantRateListByName(Integer pageNum, Integer pageSize, String merchantName) {
        Page<MerchantRate> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MerchantRate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MerchantRate::getDelFlag, "0")
                .like(MerchantRate::getMerchantName, merchantName);
        return merchantRateDao.selectPage(page, queryWrapper);
    }


    //TODO 删除商家分佣比例时，是否要同时删除商家列表中的商家，是否需要加上一个新增商家分佣比例的接口
    //TODO 当前添加商家分佣比例的方式,1.添加商家时添加该商家的分佣比例，2.通过商家审核时，添加该商家的分佣
    /**
     * 删除商家佣金比例
     *
     * @param merchantRateId 商家佣金比例id
     * @return 删除结果
     */
    @Override
    public Result<Integer> delMerchantRate(Integer merchantRateId) {
        LambdaUpdateWrapper<MerchantRate> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(MerchantRate::getMerchantRateId, merchantRateId)
                .set(MerchantRate::getDelFlag, "1");
        int row = merchantRateDao.update(null, updateWrapper);
        return row > 0 ? Result.success(row) : Result.error("删除失败");
    }

    /**
     * 获取商家默认比例
     *
     * @return 商家默认比例
     */
    @Override
    public Result<BigDecimal> getDefaultCommissionRate() {
        BigDecimal defaultCommissionRate = merchantRateDao.getDefaultCommissionRate();
        return defaultCommissionRate != null ? Result.success(defaultCommissionRate) : Result.error("获取失败");
    }

    /**
     * 更新商家默认比例
     *
     * @param commissionRate 新的商家默认比例
     * @return 更新结果
     */
    @Override
    @Transactional
    public Result<Integer> updateDefaultCommissionRate(BigDecimal commissionRate) {
        // 获取商家默认比例
        BigDecimal defaultCommissionRate = merchantRateDao.getDefaultCommissionRate();
        // 更新正在使用该默认比例的商家分佣比例
        LambdaUpdateWrapper<MerchantRate> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(MerchantRate::getCommissionRate, defaultCommissionRate)
                .eq(MerchantRate::getDelFlag, "0")
                .set(MerchantRate::getCommissionRate, commissionRate);
        merchantRateDao.update(null, updateWrapper);
        // 更新商家默认比例
        int row = merchantRateDao.updateDefaultCommissionRate(commissionRate);
        return row > 0 ? Result.success(row) : Result.error("更新失败");
    }


}


