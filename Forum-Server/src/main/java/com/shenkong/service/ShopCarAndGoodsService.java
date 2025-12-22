package com.shenkong.service;

import com.shenkong.dto.ShopCarAddGoodsDTO;
import com.shenkong.dto.ShopCarBatchDTO;
import com.shenkong.util.Result;

import java.math.BigDecimal;
import java.util.Map;

public interface ShopCarAndGoodsService {

    /**
     * 添加/修改商品数量。
     * 如果数量增减后 <= 0，会自动删除该商品项。
     */
    Result<String> addGoodsToCart(ShopCarAddGoodsDTO addGoodsDTO);

    /**
     * 批量删除购物车商品 (主购物车选中删除用这个)
     */
    Result<String> batchDeleteGoods(ShopCarBatchDTO batchDTO);

    /**
     * 批量更新选中状态 (结算前用这个)
     */
    Result<String> batchCheckGoods(ShopCarBatchDTO batchDTO);

    /**
     * 清空指定商家的购物车 (商家购物车一键清空)
     * @param outUserId 用户ID
     * @param merchantId 商家ID
     * @return 操作结果
     */
    Result<String> clearMerchantCart(Integer outUserId, Integer merchantId);

    // 1. 初始化订单（返回包含 orderId 和初始运费的对象）
    Result<Map<String, Object>> initOrder(Integer outUserId, Integer merchantId);

    // 2. 计费预览（仅供前端切换地址时回显金额，不改数据库）
    Result<BigDecimal> previewDeliveryFee(Integer outUserId,Integer merchantId, Integer addressId);

    // 3. 确认提交（最终同步地址和金额到数据库，改变订单状态）
    Result<String> updateOrderInfo(Integer outUserId, Integer orderId, Integer addressId, String remark);
}