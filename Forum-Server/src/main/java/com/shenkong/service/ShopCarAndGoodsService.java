package com.shenkong.service;

import com.shenkong.dto.ShopCarAddGoodsDTO;
import com.shenkong.dto.ShopCarBatchDTO;
import com.shenkong.util.Result;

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
}