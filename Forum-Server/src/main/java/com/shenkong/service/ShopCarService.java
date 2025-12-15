package com.shenkong.service;

import com.shenkong.util.Result;

import java.math.BigInteger;

public interface ShopCarService {

    /**
     * 确保用户的主购物车和特定商家的子购物车存在，并返回子购物车ID。
     * @param outUserId 用户ID
     * @param merchantId 商家ID
     * @return 包含子购物车ID的操作结果
     */
    Result<BigInteger> ensureSubCartExists(Integer outUserId, Integer merchantId);
}
