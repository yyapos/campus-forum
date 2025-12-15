package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.ShopCar;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ShopCarDao extends BaseMapper<ShopCar> {

    /**
     * 查找用户的 '主' 购物车 ID (preId = 0)
     * @param outUserId 外部用户ID
     * @return 主购物车的shopcarId
     */
    Long selectMainCartId(@Param("outUserId") Integer outUserId);

    /**
     * 查找商家 '子' 购物车 ID (preId = 主购物车ID, merchantId = ?)
     * @param preId 主购物车ID
     * @param merchantId 商家ID
     * @return 商家子购物车的shopcarId
     */
    Long selectSubCartId(@Param("preId") Long preId, @Param("merchantId") Integer merchantId);
}
