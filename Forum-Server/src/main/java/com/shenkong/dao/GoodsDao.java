package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Goods;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/4  9:36
 * @Version: 1.0
 */
@Mapper
public interface GoodsDao extends BaseMapper<Goods> {
    Goods  showGoods(Integer id);
    String getType(Integer id);

    List<Integer> getModel(Integer id);



    /**
     * 通过商品类型id查询商品信息
     * @param goodsTypeId 商品类型id
     * @return 商品信息列表
     */
    List<Goods> getGoodsListByTypeId(Integer goodsTypeId);

    /**
     * 通过商户id查询关联的商品信息
     * @param merchantId 商户id
     * @return 商品信息列表
     */
    List<Goods> getGoodsListByMerchantId(Integer merchantId);
}
