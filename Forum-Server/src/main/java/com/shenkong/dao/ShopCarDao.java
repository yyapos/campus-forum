package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.ShopCar;
import com.shenkong.vo.ShopCarVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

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

    /**
     * 根据商家ID查询其配置的最低起送金额
     * @param merchantId 商家ID
     * @return 最低起送金额
     */
    BigDecimal selectMinOrderAmount(@Param("merchantId") Integer merchantId);


    /**
     * 查询主购物车下的所有子购物车信息 (包含商家名称)
     */
    List<ShopCarVO> selectSubCartsByMainId(@Param("mainCartId") Long mainCartId);

    /**
     * 根据用户ID和商家ID精准查找购物车ID（用于处理并发或索引冲突）
     */
    Long selectSubCartIdByUniqueKey(@Param("outUserId") Integer outUserId, @Param("merchantId") Integer merchantId);

    /**
     * 根据商家ID查询商家详细地址
     */
    String selectMerchantAddressById(@Param("merchantId") Integer merchantId);
}
