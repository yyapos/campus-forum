package com.shenkong.service;

import com.shenkong.util.Result;
import com.shenkong.vo.ShopCarListResponseVO;

import java.math.BigInteger;

public interface ShopCarService {

    /**
     * 确保用户的主购物车和特定商家的子购物车存在，并返回子购物车ID。
     * @param outUserId 用户ID
     * @param merchantId 商家ID
     * @return 包含子购物车ID的操作结果
     */
    Result<BigInteger> ensureSubCartExists(Integer outUserId, Integer merchantId);

    /**
     * 更新指定购物车（主或子）的总金额和起送状态。
     * @param shopcarId 购物车ID
     * @param isSubCart 标记是否为子购物车（影响是否进行起送金额校验和级联更新主购物车）
     * @return 操作结果
     */
    Result<String> updateCartSummary(Long shopcarId, boolean isSubCart);
    /**
     * 查询用户的购物车列表 (树形结构)
     * @param outUserId 用户ID
     * @return 购物车详情
     */
    Result<ShopCarListResponseVO> getCartList(Integer outUserId);
    /**
     * 查询指定商家的购物车详情 (结算页专用)
     * @param outUserId 用户ID
     * @param merchantId 商家ID
     * @return 包含该商家购物车信息的列表对象
     */
    Result<ShopCarListResponseVO> getMerchantCart(Integer outUserId, Integer merchantId);
}
