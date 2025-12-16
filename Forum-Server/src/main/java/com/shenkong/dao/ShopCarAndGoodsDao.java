package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.dto.GoodsRealInfoDTO;
import com.shenkong.entity.ShopCarAndGoods;
import com.shenkong.vo.ShopCarItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface ShopCarAndGoodsDao extends BaseMapper<ShopCarAndGoods> {

    /**
     * 声明方法：DAO 层直接联查商品和规格表的实时信息
     * 对应 ShopCarAndGoodsDao.xml 中的 selectGoodsRealInfo 语句
     * @param goodsId 商品ID
     * @param modelId 型号ID (用于区分规格)
     * @return 包含实时价格、状态等信息的 DTO
     */
    GoodsRealInfoDTO selectGoodsRealInfo(@Param("goodsId") Integer goodsId, @Param("modelId") Integer modelId);


    /**
     * 计算指定子购物车中所有选中商品项的总金额。
     * @param shopcarId 子购物车ID
     * @return 选中商品的总金额
     */
    BigDecimal sumTotalAmountByCartId(@Param("shopcarId") Long shopcarId);

    /**
     * 查询子购物车下的商品详情 (关联商品表、型号表)
     */
    List<ShopCarItemVO> selectDetailedItemsByCartId(@Param("shopcarId") Long shopcarId);
}
