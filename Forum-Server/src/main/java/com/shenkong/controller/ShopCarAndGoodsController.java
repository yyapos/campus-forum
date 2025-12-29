package com.shenkong.controller;

import com.shenkong.dto.ShopCarAddGoodsDTO;
import com.shenkong.dto.ShopCarBatchDTO;
import com.shenkong.service.ShopCarAndGoodsService;
import com.shenkong.service.ShopCarService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;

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


    /**
     * 第一阶段：点击“去结算”
     * 功能：创建待支付订单，并返回订单ID及基于默认地址计算的【初始运费】。
     */
    @PostMapping("/initOrder")
    public Result<Map<String, Object>> initOrder(@RequestParam Integer outUserId, @RequestParam Integer merchantId) {
        // 返回包含 orderId 和 initialDeliveryFee 的 Map
        return shopCarAndGoodsService.initOrder(outUserId, merchantId);
    }

    /**
     * 第二阶段：运费计费预览
     * 功能：当用户在结算页【切换收货地址】时调用。仅重算运费并返回，不操作数据库。
     * 配合前端实现：实付金额 = 商品总价 (前端已知) + 此接口返回的新运费。
     */
    @GetMapping("/previewDeliveryFee")
    public Result<BigDecimal> previewDeliveryFee(
            @RequestParam Integer outUserId,
            @RequestParam Integer merchantId,
            @RequestParam Integer addressId
    ) {
        return shopCarAndGoodsService.previewDeliveryFee(outUserId,merchantId, addressId);
    }

    /**
     * 第三阶段：确认提交订单
     * 功能：用户核对金额无误后点击“提交”，持久化最终地址和金额，更改订单状态为 3 (待配送)。
     */
    @PostMapping("/updateOrderInfo")
    public Result<String> updateOrderInfo(
            @RequestParam Integer outUserId,
            @RequestParam Integer orderId,
            @RequestParam Integer addressId,
            @RequestParam(required = false) String remark // 备注
    ) {
        return shopCarAndGoodsService.updateOrderInfo(outUserId, orderId, addressId, remark);
    }

}
