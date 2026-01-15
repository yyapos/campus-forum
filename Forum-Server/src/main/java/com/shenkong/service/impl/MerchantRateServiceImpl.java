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
import java.math.RoundingMode;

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
    public Result<Integer> updateDefaultCommissionRate(String commissionRate) {
        // 1. 空值校验
        if(commissionRate==null || commissionRate.trim().isEmpty()){
            return Result.error("比例不能为空");
        }
        // 字符串转BigDecimal + 格式校验
        BigDecimal commissionRateBig;
        try {
            commissionRateBig = new BigDecimal(commissionRate.trim()).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return Result.error("比例格式错误，请输入有效数字（如0.8）");
        }

        BigDecimal oldRate = merchantRateDao.getDefaultCommissionRate(); // 获取旧值
        if (commissionRateBig.compareTo(oldRate) == 0) {
            return Result.success(0); // 或返回“无需修改，比例未变化”
        }

        // 2. 比例不能小于0（替换为转换后的BigDecimal比较）
        if(commissionRateBig.compareTo(BigDecimal.ZERO)<=0){
            return Result.error("比例不能小于0");
        }

        // 3. 获取合作方比例 + 空值兜底
        BigDecimal partnerCommissionRate = merchantRateDao.getPartnerCommissionRate();
        if (partnerCommissionRate == null) {
            partnerCommissionRate = BigDecimal.ZERO;
        }
        System.out.println("partnerCommissionRate = " + partnerCommissionRate);

        // 4. 计算合计值（使用转换后的BigDecimal）
        BigDecimal sum = partnerCommissionRate.add(commissionRateBig);
        // 核心：sum必须满足 0 ≤ sum ≤ 0.9，超出则返回错误
        if (sum.compareTo(BigDecimal.ZERO) < 0 || sum.compareTo(new BigDecimal("0.9")) > 0) {
            return Result.error("商家默认比例与合作方比例之和必须在0到0.9之间（当前合计：" + sum + "）");
        }

        // 5. 获取商家默认比例
        BigDecimal defaultCommissionRate = merchantRateDao.getDefaultCommissionRate();
        // 更新正在使用该默认比例的商家分佣比例
        LambdaUpdateWrapper<MerchantRate> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(MerchantRate::getCommissionRate, defaultCommissionRate)
                .eq(MerchantRate::getDelFlag, "0")
                .set(MerchantRate::getCommissionRate, commissionRateBig); // 替换为转换后的BigDecimal
        merchantRateDao.update(null, updateWrapper);

        // 6. 更新商家默认比例（使用转换后的BigDecimal）
        int row = merchantRateDao.updateDefaultCommissionRate(commissionRateBig);
        return row > 0 ? Result.success(row) : Result.error("更新失败");
    }

    /**
     * 更新商家分佣比例
     *
     * @param merchantRateId   商家分佣比例id
     * @param commissionRate 新的商家分佣比例
     * @return 更新结果
     */
    @Override
    public Result<Integer> updateMerchantCommissionRate(Integer merchantRateId, String commissionRate) {
        // 1. 空值校验
        if(commissionRate==null || commissionRate.trim().isEmpty()){
            return Result.error("比例不能为空");
        }
        // 字符串转BigDecimal + 格式校验
        BigDecimal commissionRateBig;
        try {
            commissionRateBig = new BigDecimal(commissionRate.trim()).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return Result.error("比例格式错误，请输入有效数字（如0.8）");
        }
        LambdaQueryWrapper<MerchantRate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MerchantRate::getMerchantRateId, merchantRateId)
                .eq(MerchantRate::getDelFlag, "0");
        MerchantRate merchantRate = merchantRateDao.selectOne(queryWrapper);
        if (merchantRate == null) {
            return Result.error("商家不存在");
        }
        BigDecimal oldRate = merchantRate.getCommissionRate(); // 获取旧值
        if (commissionRateBig.compareTo(oldRate) == 0) {
            return Result.success(0); // 或返回“无需修改，比例未变化”
        }

        // 2. 比例不能小于0（替换为转换后的BigDecimal比较）
        if(commissionRateBig.compareTo(BigDecimal.ZERO)<=0){
            return Result.error("比例不能小于0");
        }

        // 3. 获取合作方比例 + 空值兜底
        BigDecimal partnerCommissionRate = merchantRateDao.getPartnerCommissionRate();
        if (partnerCommissionRate == null) {
            partnerCommissionRate = BigDecimal.ZERO;
        }
        System.out.println("partnerCommissionRate = " + partnerCommissionRate);

        // 4. 计算合计值（使用转换后的BigDecimal）
        BigDecimal sum = partnerCommissionRate.add(commissionRateBig);
        // 核心：sum必须满足 0 ≤ sum ≤ 0.9，超出则返回错误
        if (sum.compareTo(BigDecimal.ZERO) < 0 || sum.compareTo(new BigDecimal("0.9")) > 0) {
            return Result.error("商家分佣比例与合作方比例之和必须在0到0.9之间（当前合计：" + sum + "）");
        }

        LambdaUpdateWrapper<MerchantRate> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(MerchantRate::getMerchantRateId, merchantRateId)
                .eq(MerchantRate::getDelFlag, "0")
                .set(MerchantRate::getCommissionRate, commissionRateBig);
        int row = merchantRateDao.update(null, updateWrapper);
        return row > 0 ? Result.success(row) : Result.error("更新失败");
    }


}


