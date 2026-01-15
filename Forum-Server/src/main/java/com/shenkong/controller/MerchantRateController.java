package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.MerchantRate;
import com.shenkong.service.MerchantRateService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/merchantRate")
public class MerchantRateController {

    @Autowired
    private MerchantRateService merchantRateService;

    /**
     * 获取商家佣金比例列表
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 获取结果
     */
    @RequestMapping("/getMerchantRateList")
    public Result<IPage<MerchantRate>> getMerchantRateList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return Result.success(merchantRateService.getMerchantRateList(pageNum, pageSize));
    }

    /**
     * 根据商家名模糊查询商家佣金比例列表
     * @param pageNum 页码
     * @param pageSize 页大小
     * @param merchantName 商家名
     * @return 获取结果
     */
    @RequestMapping("/getMerchantRateListByName")
    public Result<IPage<MerchantRate>> getMerchantRateListByName(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam String merchantName
    ){
        return Result.success(merchantRateService.getMerchantRateListByName(pageNum, pageSize, merchantName));
    }

    /**
     * 删除商家佣金比例
     * @param merchantRateId 商家佣金比例id
     * @return 删除结果
     */
    @RequestMapping("/delMerchantRate")
    public Result<Integer> delMerchantRate(@RequestParam Integer merchantRateId){
        return merchantRateService.delMerchantRate(merchantRateId);
    }

    /**
     * 获取默认的商家佣金比例
     * @return 获取结果
     */
    @RequestMapping("/getDefualtMerchantRate")
    public Result<BigDecimal> getDefualtcommissionRate() {
        return merchantRateService.getDefaultCommissionRate();
    }
    /**
     * 修改默认的商家佣金比例
     * @param commissionRate 新的商家佣金比例
     * @return 修改结果
     */
    @RequestMapping("/updateDefualtMerchantRate")
    public Result<Integer> updateDefualtcommissionRate(@RequestParam String commissionRate) {
        return merchantRateService.updateDefaultCommissionRate(commissionRate);
    }

    // 修改单个商家的分佣比例
    @RequestMapping("/updateMerchantRate")
    public Result<Integer> updateMerchantRate(@RequestParam Integer merchantRateId, @RequestParam String commissionRate) {
        return merchantRateService.updateMerchantCommissionRate(merchantRateId, commissionRate);
    }
}
