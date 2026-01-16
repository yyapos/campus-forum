package com.shenkong.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shenkong.dao.GoodsDao;
import com.shenkong.dao.MerchantDao;
import com.shenkong.dto.MerchantDTO;
import com.shenkong.entity.Goods;
import com.shenkong.entity.Merchant;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author 写你的名字
 * @Date 2026/1/15 下午5:23 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@RestController
@RequestMapping("/delivery")
public class DeliveryMerchantController {
    @Autowired
    private MerchantDao merchantDao;
    @Autowired
    private GoodsDao goodsDao;
    @GetMapping("/search_merchant")
    public Result searchMerchant(@RequestParam String key){
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getDelflag,"0")
                .like(Merchant::getMerchantName,key);
        Merchant merchant = merchantDao.selectOne(wrapper);
        return Result.success(merchant);

    }
    @GetMapping("/searchGoodsByfruits")
    public Result serachGoodsByfruits(){
        Integer goodsTypeId = 6;
        LambdaQueryWrapper<Goods> wrapper=  new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getGoodsTypeId,goodsTypeId)
                .eq(Goods::getDelflag,"0")
                .eq(Goods::getShelfStatus,"0");
        List<Goods> goods = goodsDao.selectList(wrapper);
        List<Integer> goodsIds = goods.stream().map(Goods::getGoodsId).collect(Collectors.toList());
        List<Integer> merchantIds = merchantDao.getMerchantIdByGoodsName(goodsIds);

        List<Merchant> merchants = merchantDao.selectBatchIds(merchantIds);
        return Result.success(merchants);
    }
}
