package com.shenkong.controller;

import com.shenkong.dto.ShopCarAddGoodsDTO;
import com.shenkong.dto.ShopCarBatchDTO;
import com.shenkong.service.ShopCarAndGoodsService;
import com.shenkong.service.ShopCarService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigInteger;

@RestController
@RequestMapping("/shopCarAndGoods")
public class ShopCarAndGoodsController {

    @Autowired
    private ShopCarService shopCarService;
    @Autowired
    private ShopCarAndGoodsService shopCarAndGoodsService;


    /**
     * 内部或测试用：确保主购物车和子购物车存在 (由 ShopCarService 处理 t_shopcar 表)
     */
    @PostMapping("/ensureSubCart")
    public Result<BigInteger> ensureSubCartExists(
            @RequestParam Integer outUserId,
            @RequestParam Integer merchantId
    ) {
        return shopCarService.ensureSubCartExists(outUserId, merchantId);
    }

    /**
     * 添加商品到购物车 (由 ShopCarAndGoodsService 处理 t_shopcar_goods 表)
     */
    @PostMapping("/addGoods")
    public Result<String> addGoodsToCart(@RequestBody ShopCarAddGoodsDTO addGoodsDTO) {
        // 将请求转发给 ShopCarAndGoodsService 处理
        return shopCarAndGoodsService.addGoodsToCart(addGoodsDTO);
    }

    /**
     * 批量删除购物车商品
     */
    @PostMapping("/batchDelete")
    public Result<String> batchDeleteGoods(@RequestBody ShopCarBatchDTO batchDTO) {
        return shopCarAndGoodsService.batchDeleteGoods(batchDTO);
    }

    /**
     * 批量选中/取消选中 (结算前调用)
     */
    @PostMapping("/batchCheck")
    public Result<String> batchCheckGoods(@RequestBody ShopCarBatchDTO batchDTO) {
        return shopCarAndGoodsService.batchCheckGoods(batchDTO);
    }

    /**
     * 清空指定商家的购物车
     */
    @PostMapping("/clearCart")
    public Result<String> clearMerchantCart(@RequestParam Integer outUserId, @RequestParam Integer merchantId) {
        return shopCarAndGoodsService.clearMerchantCart(outUserId, merchantId);
    }


}
