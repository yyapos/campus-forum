package com.shenkong.controller;

import com.shenkong.service.ShopCarService;
import com.shenkong.util.Result;
import com.shenkong.vo.ShopCarListResponseVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigInteger;

@RestController
@RequestMapping("/shopCar")
public class ShopCarController {

    @Autowired
    private ShopCarService shopCarService;

    /**
     * 接口用于确保主购物车和子购物车存在 (通常用于添加商品前的准备步骤)
     * @param outUserId 用户ID
     * @param merchantId 商家ID
     * @return 子购物车ID
     */
    @PostMapping("/ensureSubCart")
    public Result<BigInteger> ensureSubCartExists(
            @RequestParam Integer outUserId,
            @RequestParam Integer merchantId
    ) {
        return shopCarService.ensureSubCartExists(outUserId, merchantId);
    }

    /**
     * 查询购物车列表 (GET)
     */
    @GetMapping("/list")
    public Result<ShopCarListResponseVO> getCartList(@RequestParam Integer outUserId) {
        return shopCarService.getCartList(outUserId);
    }

    /**
     * 结算前预览：查询指定用户在指定商家的购物车详情
     * 用于在结算界面展示商品列表和金额
     */
    @GetMapping("/getMerchantCart")
    public Result<ShopCarListResponseVO> getMerchantCart(
            @RequestParam Integer outUserId,
            @RequestParam Integer merchantId
    ) {
        return shopCarService.getMerchantCart(outUserId, merchantId);
    }
}
