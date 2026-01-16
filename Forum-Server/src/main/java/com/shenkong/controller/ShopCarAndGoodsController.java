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
     * 功能：创建待支付订单（状态1），并返回支付批次号 (payBatchNum) 及初始运费。
     * 注意：此时生成的订单已关联统一的支付编号。
     */
    @PostMapping("/initOrder")
    public Result<Map<String, Object>> initOrder(@RequestParam Integer outUserId, @RequestParam Integer merchantId) {
        return shopCarAndGoodsService.initOrder(outUserId, merchantId);
    }

    /**
     * 第二阶段：运费计费预览
     * 功能：当用户在结算页切换收货地址时调用，仅重算运费。
     */
    @GetMapping("/previewDeliveryFee")
    public Result<BigDecimal> previewDeliveryFee(
            @RequestParam Integer outUserId,
            @RequestParam Integer merchantId,
            @RequestParam Integer addressId
    ) {
        return shopCarAndGoodsService.previewDeliveryFee(outUserId, merchantId, addressId);
    }

    /**
     * 第三阶段：确认提交订单 (订单信息固化)
     * 功能：锁定最终地址和金额。
     * 修改点：改为通过 payBatchNum 锁定该批次下所有子订单，订单状态保持为待付款 (1)。
     */
    @PostMapping("/updateOrderInfo")
    public Result<String> updateOrderInfo(@RequestBody Map<String, Object> params) {
        // 从 Map 中手动提取参数
        Integer outUserId = (Integer) params.get("outUserId");
        String payBatchNum = (String) params.get("payBatchNum");
        Integer addressId = (Integer) params.get("addressId");

        // 处理 remark：将 Map 对象转回 JSON 字符串传给 Service 层
        Object remarkObj = params.get("remark");
        String remarkJson = "";
        if (remarkObj != null) {
            // 使用 fastjson 将 Map 转为字符串
            remarkJson = com.alibaba.fastjson.JSON.toJSONString(remarkObj);
        }

        return shopCarAndGoodsService.updateOrderInfo(outUserId, payBatchNum, addressId, remarkJson);
    }

    /**
     * 主购物车结算：点击“去结算”
     * 功能：一键为勾选的所有商家生成子订单。
     */
    @PostMapping("/initMainCartOrder")
    public Result<Map<String, Object>> initMainCartOrder(@RequestParam Integer outUserId) {
        return shopCarAndGoodsService.initMainCartOrder(outUserId);
    }

}